package srpmixins.sourcedim;

import srpmixins.config.ConfigHandler;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteBush;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteStain;
import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPFluids;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.terraingen.*;
import net.minecraftforge.fml.common.eventhandler.Event;

import srpmixins.sourcedim.biomes.SourceBiomes;
import srpmixins.sourcedim.ruins.CavernFossils;
import srpmixins.sourcedim.ruins.ColonyBuildings;
import srpmixins.sourcedim.ruins.SourceFeatures;
import srpmixins.sourcedim.ruins.ParasiteStrongholdGen;
import srpmixins.sourcedim.ruins.ParasiteVillageGen;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class SRPChunkGenerator implements IChunkGenerator {
    protected static final IBlockState AIR = Blocks.AIR.getDefaultState();
    protected static final IBlockState PARABLOCK = SRPBlocks.ParasiteStain.getDefaultState();//Blocks.STONE.getDefaultState();
    protected static final IBlockState BEDROCK = Blocks.BEDROCK.getDefaultState();
    protected static final IBlockState DEADBLOOD = SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState();
    protected static final IBlockState PARABLOCK2 = SRPBlocks.ParasiteRubble.getDefaultState();

    // ---------------------------------------------------------------------------------------------------------------
    // World shape
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Number of vertical noise cells. Each cell is 8 blocks tall, so the terrain is {@code HEIGHT_CELLS * 8} blocks tall.
     * The nether uses 16 (128 blocks). Can't be more than 32, because a chunk only holds 256 blocks.
     */
    private static int HEIGHT_CELLS = 32;

    /**
     * Sea level of the generator. It isn't a real sea. It's the reference height for the rubble band
     * ({@link #RUBBLE_MIN_Y}/{@link #RUBBLE_MAX_Y}) and for where cleared surface blocks turn into deadblood
     * instead of air. Minecraft itself gets {@link #LIGHTING_SEA_LEVEL} instead.
     */
    private static int SEA_LEVEL = 63;

    /**
     * Every empty block below this y becomes deadblood. The nether uses 32 (lava) for its lava sea. This is kept low
     * so only the deepest pits get some deadblood, most of it comes from the lakes instead (see the structure config).
     */
    private static int DEADBLOOD_LEVEL = 12;

    // ---------------------------------------------------------------------------------------------------------------
    // Deadblood lakes
    // ---------------------------------------------------------------------------------------------------------------

    /** Attempts are dropped if they don't find any cavern air in this many random heights. */
    private static int CAVERN_LAKE_HEIGHT_TRIES = 8;

    // ---------------------------------------------------------------------------------------------------------------
    // Density noise
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Horizontal scale of the min/max limit noise, per noise cell. Higher values mean smaller, more frequent caverns
     * and pillars, and lower values mean bigger, smoother shapes.
     */
    private static double LIMIT_NOISE_SCALE_XZ = 684.412D;

    /**
     * Vertical scale of the min/max limit noise, per noise cell. Because cells are 8 blocks tall and 4 wide,
     * the default (3x the horizontal value) changes 1.5x faster per block vertically than horizontally, so shapes
     * come out squashed. Lower it to get taller chambers and pillars.
     */
    private static double LIMIT_NOISE_SCALE_Y = 2053.236D;

    /**
     * The limit noise values are divided by this. Lower values make the raw noise matter more compared to the
     * flat offsets (layering, solid floor/ceiling), giving more chaotic terrain. Higher values let those offsets
     * shape the terrain more.
     */
    private static double LIMIT_NOISE_DIVISOR = 512.0D;

    /** Horizontal scale of the selector noise, per noise cell. Controls how large the areas following only min or only max are. */
    private static double SELECTOR_NOISE_SCALE_XZ = 8.555150000000001D;

    /** Vertical scale of the selector noise, per noise cell. */
    private static double SELECTOR_NOISE_SCALE_Y = 34.2206D;

    /**
     * Selector noise values from -SPREAD to +SPREAD blend the min and max limit noise, and anything outside that
     * range uses only one of them. Higher values give wider, smoother blend zones between the two terrain styles.
     */
    private static double SELECTOR_SPREAD = 10.0D;

    // ---------------------------------------------------------------------------------------------------------------
    // Vertical shaping
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * How many full cosine waves of "lean to air / lean to solid" go over the whole height. With the default
     * of 3 over 256 blocks, caverns open up more often around y=88 and y=176. Use 6 for the nether's band spacing.
     */
    private static double LAYER_WAVE_COUNT = 3.0D;

    /** How strongly the layer waves push density, in either direction. 0 turns layering off. */
    private static double LAYER_STRENGTH = 2.0D;

    /**
     * How many noise cells at the bottom get pushed towards solid. That's 32 blocks with the default of 4.
     * The push grows cubically towards the edge, which makes the solid floor. The top has no push anymore,
     * the cavern ceiling comes from the surface crust instead (see {@link #CAVE_TOP_Y}).
     */
    private static double EDGE_SOLID_CELLS = 4.0D;

    /** Strength of the floor push. The outermost cell gets {@code EDGE_SOLID_STRENGTH * EDGE_SOLID_CELLS³} extra density. */
    private static double EDGE_SOLID_STRENGTH = 10.0D;

    // ---------------------------------------------------------------------------------------------------------------
    // Surface world
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Above this y, the cavern terrain starts blending into the surface terrain. Over {@link #CAVE_TRANSITION_HEIGHT}
     * blocks it fully turns into surface terrain, whose density is strongly solid this far below the surface.
     * That blend is what closes the caverns off with a ceiling (the crust).
     */
    private static int CAVE_TOP_Y = 160;

    /** Height of the blend from cavern terrain to surface terrain, in blocks. */
    private static int CAVE_TRANSITION_HEIGHT = 16;

    /**
     * Sea level that Minecraft gets told (World#setSeaLevel), separate from {@link #SEA_LEVEL}. When a chunk gets lit
     * for the first time, Minecraft runs a light update for every air block under a solid block, from the top down to
     * the sea level. At 63 that's all the cavern air, which made chunk loading very laggy. Inside the crust, the pass
     * stops there. Lighting in the caverns still updates normally afterwards.
     */
    private static int LIGHTING_SEA_LEVEL = CAVE_TOP_Y + CAVE_TRANSITION_HEIGHT;

    /** Average y of the overgrown surface. */
    private static double SURFACE_BASE_Y = 200.0D;

    /** How far the surface goes up and down from {@link #SURFACE_BASE_Y}, in blocks (roughly, for most of the terrain). */
    private static double SURFACE_HEIGHT_VARIATION = 12.0D;

    /**
     * Horizontal scale of the surface height noise, per noise cell. The largest hills are roughly
     * {@code 4 * 128 / SURFACE_NOISE_SCALE_XZ} blocks wide. Higher values mean smaller, bumpier hills.
     */
    private static double SURFACE_NOISE_SCALE_XZ = 4.0D;

    /** The raw surface height noise is divided by this to get it into about -1..1. */
    private static double SURFACE_NOISE_DIVISOR = 50.0D;

    /**
     * Density gained per block below the surface (and lost per block above). Higher values make a sharper,
     * cleaner surface. Lower values let {@link #SURFACE_DETAIL_WEIGHT} create more overhangs and floating lumps.
     */
    private static double SURFACE_STEEPNESS = 2.0D;

    /**
     * How much of the 3D cavern noise gets mixed into the surface terrain. This makes the surface lumpy and organic
     * instead of clean overworld hills. 0 gives a pure heightmap.
     */
    private static double SURFACE_DETAIL_WEIGHT = 0.3D;

    // ---------------------------------------------------------------------------------------------------------------
    // Tears (openings between surface and caverns)
    // ---------------------------------------------------------------------------------------------------------------

    /** Horizontal scale of the tear noise, per noise cell. Lower values mean bigger tears that are further apart. */
    private static double TEAR_NOISE_SCALE_XZ = 0.35D;

    /** Tear noise (about -5..5) has to be above this for a tear. Higher values mean fewer, smaller tears. */
    private static double TEAR_THRESHOLD = 4.2D;

    /** Over how much tear noise above the threshold a tear goes from just starting to fully open. Higher values give softer edges. */
    private static double TEAR_EDGE_WIDTH = 0.6D;

    /** Density removed in the middle of a tear. Has to beat the crust density to cut through it. */
    private static double TEAR_STRENGTH = 120.0D;

    /** Tears cut down to this y, into the top of the caverns. */
    private static int TEAR_BOTTOM_Y = CAVE_TOP_Y - 24;

    /**
     * Number of top noise cells that fade linearly towards {@link #TOP_FADE_DENSITY}. With the default edge push,
     * this only thins the ceiling by about one block.
     */
    private static int TOP_FADE_CELLS = 3;

    /** Density the topmost noise cell fades to. Negative means air. */
    private static double TOP_FADE_DENSITY = -10.0D;

    // ---------------------------------------------------------------------------------------------------------------
    // Surface
    // ---------------------------------------------------------------------------------------------------------------

    /** Maximum bedrock thickness at the bottom and top. Each column gets between 1 and this many layers. */
    private static int BEDROCK_MAX_THICKNESS = 5;

    /** Lowest y where surfaces can become rubble ({@code PARABLOCK2}). */
    private static int RUBBLE_MIN_Y = SEA_LEVEL - 3;

    /** Highest y where surfaces can become rubble ({@code PARABLOCK2}). */
    private static int RUBBLE_MAX_Y = SEA_LEVEL + 2;

    /** Horizontal scale of the rubble noise, per block. Higher values mean smaller, more scattered rubble patches. */
    private static double RUBBLE_NOISE_SCALE = 0.03125D;

    /** Random value from 0 to this, added to the rubble noise per column. Higher values mean more rubble with fuzzier edges. */
    private static double RUBBLE_RANDOM_BIAS = 0.2D;

    /** Horizontal scale of the surface depth noise, per block. */
    private static double SURFACE_DEPTH_NOISE_SCALE = 0.0625D;

    /** Base surface layer thickness in blocks, before noise. */
    private static double SURFACE_DEPTH_BASE = 3.0D;

    /**
     * The surface depth noise is divided by this. Lower values mean more variation in thickness, including more
     * columns at 0 or less, where the top block is removed (holes and deadblood puddles).
     */
    private static double SURFACE_DEPTH_NOISE_DIVISOR = 3.0D;

    /** Carved tunnels fill with deadblood instead of air below this y. */
    private static int TUNNEL_DEADBLOOD_LEVEL = 10;

    /**
     * Horizontal scale of the stain variant noise, per block. It picks which {@link BlockParasiteStain} variant
     * the top layer of a column gets. Higher values mean smaller, more scattered patches.
     */
    private static double STAIN_VARIANT_NOISE_SCALE = 0.04D;

    /** Stain variant noise (about -5..5) above this makes the top layer FLESH. Lower values mean more flesh. */
    private static double STAIN_FLESH_THRESHOLD = 1.5D;

    // ---------------------------------------------------------------------------------------------------------------
    // Decoration
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Chance for each surface floor block (above {@link #CAVE_TOP_Y}) to roll SRP's biome features, the same way SRP
     * does it for every block it infests in the overworld. The actual feature chances come from SRP's world config
     * (Biome Tree chance etc). 1 matches the overworld infestation.
     */
    private static double SURFACE_FLOOR_FEATURE_CHANCE = 1.0D;

    /** Same as {@link #SURFACE_FLOOR_FEATURE_CHANCE}, for cavern floor blocks. */
    private static double CAVERN_FLOOR_FEATURE_CHANCE = 1.0D;

    private final World world;
    private final Random rand;

    double[] selectorNoiseBuffer;
    double[] minLimitNoiseBuffer;
    double[] maxLimitNoiseBuffer;
    double[] depthNoiseBuffer;
    public NoiseGeneratorOctaves scaleNoise;
    public NoiseGeneratorOctaves depthNoise;
    private NoiseGeneratorOctaves minLimitNoise;
    private NoiseGeneratorOctaves maxLimitNoise;
    private NoiseGeneratorOctaves selectorNoise;
    private NoiseGeneratorOctaves surfaceHeightNoise;
    private NoiseGeneratorOctaves tearNoise;
    private NoiseGeneratorOctaves stainVariantNoise;
    private double[] surfaceHeightNoiseBuffer;
    private double[] tearNoiseBuffer;
    private double[] stainVariantNoiseBuffer = new double[256];

    private double[] densityField;
    /** Biomes of the chunk being generated, indexed z * 16 + x. */
    private Biome[] biomeBuffer;

    private double[] slowsandNoise = new double[256];
    private double[] depthBuffer = new double[256];
    private NoiseGeneratorOctaves slowsandGravelNoiseGen;
    private NoiseGeneratorOctaves parablockExculsivityNoiseGen;
    private MapGenBase genCaves = new MapGenSourceCaves();
    private ParasiteVillageGen villageGen = new ParasiteVillageGen();
    /** Strongholds end just below the surface, mostly in the crust */
    private ParasiteStrongholdGen strongholdGen = new ParasiteStrongholdGen(CAVE_TOP_Y + CAVE_TRANSITION_HEIGHT, (int) SURFACE_BASE_Y - 14);

    public SRPChunkGenerator(World worldIn, long seed) {
        this.world = worldIn;
        this.rand = new Random(seed);
        this.minLimitNoise = new NoiseGeneratorOctaves(this.rand, 16);
        this.maxLimitNoise = new NoiseGeneratorOctaves(this.rand, 16);
        this.selectorNoise = new NoiseGeneratorOctaves(this.rand, 8);
        this.slowsandGravelNoiseGen = new NoiseGeneratorOctaves(this.rand, 4);
        this.parablockExculsivityNoiseGen = new NoiseGeneratorOctaves(this.rand, 4);
        this.scaleNoise = new NoiseGeneratorOctaves(this.rand, 10);
        this.depthNoise = new NoiseGeneratorOctaves(this.rand, 16);
        //Created after the others so the existing noise keeps its seeds
        this.surfaceHeightNoise = new NoiseGeneratorOctaves(this.rand, 8);
        this.tearNoise = new NoiseGeneratorOctaves(this.rand, 4);
        this.stainVariantNoise = new NoiseGeneratorOctaves(this.rand, 4);
        worldIn.setSeaLevel(LIGHTING_SEA_LEVEL);

        InitNoiseGensEvent.ContextHell ctx = new InitNoiseGensEvent.ContextHell(minLimitNoise, maxLimitNoise, selectorNoise, slowsandGravelNoiseGen, parablockExculsivityNoiseGen, scaleNoise, depthNoise);
        ctx = TerrainGen.getModdedNoiseGenerators(worldIn, this.rand, ctx);
        this.minLimitNoise = ctx.getLPerlin1();
        this.maxLimitNoise = ctx.getLPerlin2();
        this.selectorNoise = ctx.getPerlin();
        this.slowsandGravelNoiseGen = ctx.getPerlin2();
        this.parablockExculsivityNoiseGen = ctx.getPerlin3();
        this.scaleNoise = ctx.getScale();
        this.depthNoise = ctx.getDepth();
        this.genCaves = TerrainGen.getModdedMapGen(genCaves, InitMapGenEvent.EventType.CAVE);
        //Other mods can swap the village generator, but the ruin decay needs ours, so only accept compatible ones
        MapGenBase moddedVillageGen = TerrainGen.getModdedMapGen(villageGen, InitMapGenEvent.EventType.VILLAGE);
        if (moddedVillageGen instanceof ParasiteVillageGen) this.villageGen = (ParasiteVillageGen) moddedVillageGen;
        MapGenBase moddedStrongholdGen = TerrainGen.getModdedMapGen(strongholdGen, InitMapGenEvent.EventType.STRONGHOLD);
        if (moddedStrongholdGen instanceof ParasiteStrongholdGen) this.strongholdGen = (ParasiteStrongholdGen) moddedStrongholdGen;
    }

    @Override @Nonnull
    public Chunk generateChunk(int x, int z) {
        this.rand.setSeed((long) x * 341873128712L + (long) z * 132897987541L);
        ChunkPrimer chunkprimer = new ChunkPrimer();
        //Biomes first, the surface blocks depend on them
        this.biomeBuffer = this.world.getBiomeProvider().getBiomes(this.biomeBuffer, x * 16, z * 16, 16, 16, false);
        this.fillTerrainFromDensity(x, z, chunkprimer);
        this.buildSurfaces(x, z, chunkprimer);
        this.genCaves.generate(this.world, x, z, chunkprimer);
        this.villageGen.generate(this.world, x, z, chunkprimer);
        this.strongholdGen.generate(this.world, x, z, chunkprimer);

        Chunk chunk = new Chunk(this.world, chunkprimer, x, z);

        byte[] biomeIds = chunk.getBiomeArray();
        for (int i = 0; i < biomeIds.length; i++) biomeIds[i] = (byte) Biome.getIdForBiome(this.biomeBuffer[i]);

        chunk.resetRelightChecks();
        return chunk;
    }

    /**
     * Fills the chunk with its base terrain. Calculates the coarse density grid with {@link #generateDensityField},
     * then interpolates it trilinearly so every cell of 4x8x4 blocks gets its own density value.
     * Blocks with density above 0 become {@code PARABLOCK}. Every other block becomes {@code DEADBLOOD} below
     * {@link #DEADBLOOD_LEVEL} and air above it.
     *
     * @param cx chunk x coordinate
     * @param cz chunk z coordinate
     * @param primer chunk primer to place the blocks in
     */
    public void fillTerrainFromDensity(int cx, int cz, ChunkPrimer primer) {
        int cellsY = HEIGHT_CELLS;
        int pointsY = cellsY + 1;
        this.densityField = this.generateDensityField(this.densityField, cx * 4, 0, cz * 4, 5, pointsY, 5);

        for (int bigx = 0; bigx < 4; ++bigx) for (int bigz = 0; bigz < 4; ++bigz) for (int bigy = 0; bigy < cellsY; ++bigy) {
            double x0y0z0 = this.densityField[(bigx * 5 + bigz) * pointsY + bigy];
            double x0y0z1 = this.densityField[(bigx * 5 + bigz + 1) * pointsY + bigy];
            double x1y0z0 = this.densityField[((bigx + 1) * 5 + bigz) * pointsY + bigy];
            double x1y0z1 = this.densityField[((bigx + 1) * 5 + bigz + 1) * pointsY + bigy];
            double dVdy_at_x0z0 = (this.densityField[((bigx) * 5 + bigz) * pointsY + bigy + 1] - x0y0z0) * 0.125D;
            double dVdy_at_x0z1 = (this.densityField[((bigx) * 5 + bigz + 1) * pointsY + bigy + 1] - x0y0z1) * 0.125D;
            double dVdy_at_x1z0 = (this.densityField[((bigx + 1) * 5 + bigz) * pointsY + bigy + 1] - x1y0z0) * 0.125D;
            double dVdy_at_x1z1 = (this.densityField[((bigx + 1) * 5 + bigz + 1) * pointsY + bigy + 1] - x1y0z1) * 0.125D;

            for (int smally = 0; smally < 8; ++smally) {
                double d10 = x0y0z0;
                double d11 = x0y0z1;
                double dVdx_at_z0 = (x1y0z0 - x0y0z0) * 0.25D;
                double dVdx_at_z1 = (x1y0z1 - x0y0z1) * 0.25D;

                for (int smallx = 0; smallx < 4; ++smallx) {
                    double d15 = d10;
                    double dVdz_at_x0 = (d11 - d10) * 0.25D;

                    for (int smallz = 0; smallz < 4; ++smallz) {
                        IBlockState iblockstate = null;

                        if (bigy * 8 + smally < DEADBLOOD_LEVEL) iblockstate = DEADBLOOD;
                        if (d15 > 0.0D) iblockstate = PARABLOCK;

                        int x = smallx + bigx * 4;
                        int y = smally + bigy * 8;
                        int z = smallz + bigz * 4;
                        primer.setBlockState(x, y, z, iblockstate);
                        d15 += dVdz_at_x0;
                    }

                    d10 += dVdx_at_z0;
                    d11 += dVdx_at_z1;
                }

                x0y0z0 += dVdy_at_x0z0;
                x0y0z1 += dVdy_at_x0z1;
                x1y0z0 += dVdy_at_x1z0;
                x1y0z1 += dVdy_at_x1z1;
            }
        }
    }

    /**
     * Calculates the coarse 3D density grid that {@link #fillTerrainFromDensity} interpolates between.
     * There is one grid point every 4 blocks horizontally and every 8 blocks vertically. A point's density
     * comes from blending the min and max limit noise with the selector noise and then subtracting a height-only
     * offset, which stacks the caverns in layers and makes the floor solid. Above {@link #CAVE_TOP_Y} it blends into
     * the surface terrain (a heightmap around {@link #SURFACE_BASE_Y} with some of the 3D noise mixed in), which makes
     * the crust over the caverns and the overgrown surface on top. Tears cut through the crust in a few places.
     * The top {@link #TOP_FADE_CELLS} cells fade towards {@link #TOP_FADE_DENSITY}.
     * A Forge {@link ChunkGeneratorEvent.InitNoiseField} listener can replace the whole field by denying the event.
     *
     * @param bufferIn array to reuse for the result; a new one is allocated if null
     * @param nx x coordinate of the first grid point, in noise cells (chunk x * 4)
     * @param ny y coordinate of the first grid point, in noise cells
     * @param nz z coordinate of the first grid point, in noise cells (chunk z * 4)
     * @param sizeX number of grid points along x
     * @param sizeY number of grid points along y
     * @param sizeZ number of grid points along z
     * @return the density field, indexed as {@code (x * sizeZ + z) * sizeY + y}; values above 0 are solid
     */
    private double[] generateDensityField(double[] bufferIn, int nx, int ny, int nz, int sizeX, int sizeY, int sizeZ) {
        if (bufferIn == null) bufferIn = new double[sizeX * sizeY * sizeZ];

        ChunkGeneratorEvent.InitNoiseField event = new ChunkGeneratorEvent.InitNoiseField(this, bufferIn, nx, ny, nz, sizeX, sizeY, sizeZ);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.getResult() == Event.Result.DENY)
            return event.getNoisefield();

        this.depthNoiseBuffer = this.depthNoise.generateNoiseOctaves(this.depthNoiseBuffer, nx, ny, nz, sizeX, 1, sizeZ, 100.0D, 0.0D, 100.0D);
        this.selectorNoiseBuffer = this.selectorNoise.generateNoiseOctaves(this.selectorNoiseBuffer, nx, ny, nz, sizeX, sizeY, sizeZ, SELECTOR_NOISE_SCALE_XZ, SELECTOR_NOISE_SCALE_Y, SELECTOR_NOISE_SCALE_XZ);
        this.minLimitNoiseBuffer = this.minLimitNoise.generateNoiseOctaves(this.minLimitNoiseBuffer, nx, ny, nz, sizeX, sizeY, sizeZ, LIMIT_NOISE_SCALE_XZ, LIMIT_NOISE_SCALE_Y, LIMIT_NOISE_SCALE_XZ);
        this.maxLimitNoiseBuffer = this.maxLimitNoise.generateNoiseOctaves(this.maxLimitNoiseBuffer, nx, ny, nz, sizeX, sizeY, sizeZ, LIMIT_NOISE_SCALE_XZ, LIMIT_NOISE_SCALE_Y, LIMIT_NOISE_SCALE_XZ);
        this.surfaceHeightNoiseBuffer = this.surfaceHeightNoise.generateNoiseOctaves(this.surfaceHeightNoiseBuffer, nx, 0, nz, sizeX, 1, sizeZ, SURFACE_NOISE_SCALE_XZ, 1.0D, SURFACE_NOISE_SCALE_XZ);
        this.tearNoiseBuffer = this.tearNoise.generateNoiseOctaves(this.tearNoiseBuffer, nx, 0, nz, sizeX, 1, sizeZ, TEAR_NOISE_SCALE_XZ, 1.0D, TEAR_NOISE_SCALE_XZ);
        int unrolled_idx = 0;
        double[] verticalOffsets = new double[sizeY];

        for (int bigy = 0; bigy < sizeY; ++bigy) {
            verticalOffsets[bigy] = Math.cos((double) bigy * Math.PI * (2.0D * LAYER_WAVE_COUNT) / (double) sizeY) * LAYER_STRENGTH;
            double distToEdge = bigy; //Only the bottom gets pushed solid

            if (distToEdge < EDGE_SOLID_CELLS) {
                distToEdge = EDGE_SOLID_CELLS - distToEdge;
                verticalOffsets[bigy] -= distToEdge * distToEdge * distToEdge * EDGE_SOLID_STRENGTH;
            }
        }

        for (int bigx = 0; bigx < sizeX; ++bigx) for (int bigz = 0; bigz < sizeZ; ++bigz) {
            int column = bigx * sizeZ + bigz;
            double surfaceY = SURFACE_BASE_Y + this.surfaceHeightNoiseBuffer[column] / SURFACE_NOISE_DIVISOR * SURFACE_HEIGHT_VARIATION;
            //0 outside of tears, 1 in the middle of a tear
            double tear = Math.max(0.0D, Math.min(1.0D, (this.tearNoiseBuffer[column] - TEAR_THRESHOLD) / TEAR_EDGE_WIDTH));

            for (int bigy = 0; bigy < sizeY; ++bigy) {
                double verticalOffset = verticalOffsets[bigy];
                double minLimit = this.minLimitNoiseBuffer[unrolled_idx] / LIMIT_NOISE_DIVISOR;
                double maxLimit = this.maxLimitNoiseBuffer[unrolled_idx] / LIMIT_NOISE_DIVISOR;
                double selector = (this.selectorNoiseBuffer[unrolled_idx] / SELECTOR_SPREAD + 1.0D) / 2.0D;
                double density;

                //Step function between minLimit and maxLimit stepped linearly using selector (linear part at selector between 0 and 1)
                if (selector < 0.0D) {
                    density = minLimit;
                } else if (selector > 1.0D) {
                    density = maxLimit;
                } else {
                    density = minLimit + (maxLimit - minLimit) * selector;
                }

                double rawNoise = density;
                density -= verticalOffset;

                //Above CAVE_TOP_Y, blend from cavern terrain into surface terrain. The surface terrain is strongly
                //solid this far below the surface, which makes the crust and closes the caverns off.
                int blockY = (ny + bigy) * 8;
                double surfaceBlend = Math.max(0.0D, Math.min(1.0D, (double) (blockY - CAVE_TOP_Y) / CAVE_TRANSITION_HEIGHT));
                if (surfaceBlend > 0.0D) {
                    double surfaceDensity = (surfaceY - blockY) * SURFACE_STEEPNESS + rawNoise * SURFACE_DETAIL_WEIGHT;
                    density = density * (1.0D - surfaceBlend) + surfaceDensity * surfaceBlend;
                }

                //Tears cut through the crust, connecting the surface with the caverns below
                if (tear > 0.0D && blockY >= TEAR_BOTTOM_Y) {
                    density -= tear * TEAR_STRENGTH;
                }

                //The top TOP_FADE_CELLS noise cells fade linearly towards TOP_FADE_DENSITY
                int fadeStart = sizeY - 1 - TOP_FADE_CELLS;
                if (bigy > fadeStart) {
                    double topFade = ((float) (bigy - fadeStart) / (float) TOP_FADE_CELLS); //0 at fadeStart, 1 at the top cell
                    density = density * (1 - topFade) + TOP_FADE_DENSITY * topFade;
                }

                bufferIn[unrolled_idx] = density;
                ++unrolled_idx;
            }
        }

        return bufferIn;
    }

    /**
     * Places the surface layer on the base terrain. Puts bedrock with a jagged edge at the bottom and top of the world.
     * Within a few blocks of sea level, the surface is randomly swapped for {@code PARABLOCK2} patches based on
     * the rubble noise. Where the surface depth noise is 0 or less, the top block is cleared, and below sea level
     * the cleared space fills with {@code DEADBLOOD}. A Forge ReplaceBiomeBlocks listener can cancel this step.
     *
     * @param cx chunk x coordinate
     * @param cz chunk z coordinate
     * @param primer chunk primer that already holds the base terrain
     */
    public void buildSurfaces(int cx, int cz, ChunkPrimer primer) {
        if (!ForgeEventFactory.onReplaceBiomeBlocks(this, cx, cz, primer, this.world)) return;
        int yAboveSeaLevel = SEA_LEVEL + 1;
        this.slowsandNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.slowsandNoise, cx * 16, cz * 16, 0, 16, 16, 1, RUBBLE_NOISE_SCALE, RUBBLE_NOISE_SCALE, 1.0D);
        this.depthBuffer = this.parablockExculsivityNoiseGen.generateNoiseOctaves(this.depthBuffer, cx * 16, cz * 16, 0, 16, 16, 1, SURFACE_DEPTH_NOISE_SCALE, SURFACE_DEPTH_NOISE_SCALE, SURFACE_DEPTH_NOISE_SCALE);
        this.stainVariantNoiseBuffer = this.stainVariantNoise.generateNoiseOctaves(this.stainVariantNoiseBuffer, cx * 16, cz * 16, 0, 16, 16, 1, STAIN_VARIANT_NOISE_SCALE, STAIN_VARIANT_NOISE_SCALE, 1.0D);

        for (int z = 0; z < 16; ++z) for (int x = 0; x < 16; ++x) {
            boolean shouldPlaceOtherBlock = this.slowsandNoise[z + x * 16] + this.rand.nextDouble() * RUBBLE_RANDOM_BIAS > 0.0D;
            int l = (int) (this.depthBuffer[z + x * 16] / SURFACE_DEPTH_NOISE_DIVISOR + SURFACE_DEPTH_BASE + this.rand.nextDouble() * 0.25D);
            int i1 = -1;
            //Top layer of this column: plain stain, or a flesh patch
            double variantNoise = this.stainVariantNoiseBuffer[z + x * 16];
            SourceBiomes.Settings biomeSettings = SourceBiomes.settings(this.biomeBuffer[z * 16 + x]);
            IBlockState topState = SourceBiomes.topBlock(biomeSettings.palette, variantNoise, STAIN_FLESH_THRESHOLD);
            IBlockState iblockstate = topState;
            IBlockState iblockstate1 = topState;

            int yMax = HEIGHT_CELLS * 8 - 1;
            for (int y = yMax; y >= 0; --y) {
                if (y <= this.rand.nextInt(BEDROCK_MAX_THICKNESS)) {
                    //Bedrock below. The top is open to the sky.
                    primer.setBlockState(x, y, z, BEDROCK);
                } else {
                    IBlockState primerState = primer.getBlockState(x, y, z);
                    primer.setBlockState(x,y,z, primerState);

                    if (primerState.getMaterial() != Material.AIR) {
                        if (primerState.getBlock() == SRPBlocks.ParasiteStain) {
                            if (i1 == -1) {
                                if (l <= 0) {
                                    iblockstate = AIR;
                                    iblockstate1 = topState;
                                } else if (y >= RUBBLE_MIN_Y && y <= RUBBLE_MAX_Y) {
                                    iblockstate = topState;
                                    iblockstate1 = topState;

                                    if (shouldPlaceOtherBlock) {
                                        iblockstate = PARABLOCK2;
                                        iblockstate1 = PARABLOCK2;
                                    }
                                }

                                if (y < yAboveSeaLevel && iblockstate.getMaterial() == Material.AIR) {
                                    iblockstate = DEADBLOOD;
                                }

                                i1 = l;

                                if (y >= yAboveSeaLevel - 1) {
                                    primer.setBlockState(x, y, z, iblockstate);
                                } else {
                                    primer.setBlockState(x, y, z, iblockstate1);
                                }
                            } else if (i1 > 0) {
                                --i1;
                                primer.setBlockState(x, y, z, iblockstate1);
                            }
                        }
                    } else {
                        i1 = -1;
                    }
                }
            }
        }
    }

    @Override
    public void populate(int cx, int cz) {
        BlockFalling.fallInstantly = true;
        ForgeEventFactory.onChunkPopulate(true, this, this.world, this.rand, cx, cz, false);

        BlockPos chunkPos = new BlockPos(cx * 16, 0, cz * 16);
        ChunkPos forgeChunkPos = new ChunkPos(cx, cz);

        //Ruins and lakes go first, so nothing that gets decorated afterwards gets dug away by them
        boolean hasVillage = this.villageGen.generateStructure(this.world, this.rand, forgeChunkPos);
        if (hasVillage) this.villageGen.decay(this.world, this.rand, forgeChunkPos);
        this.strongholdGen.generateRuin(this.world, this.rand, forgeChunkPos);

        //Like vanilla, no lakes in chunks with a village
        if (!hasVillage && TerrainGen.populate(this, this.world, this.rand, cx, cz, hasVillage, PopulateChunkEvent.Populate.EventType.LAKE)) {
            this.generateDeadbloodLakes(chunkPos);
        }

        //Before decorating, so the fossils don't overwrite bushes. They aren't terrain blocks, so nothing grows on them.
        SourceBiomes.Settings chunkBiome = SourceBiomes.settings(this.world.getBiome(chunkPos.add(16, 0, 16)));
        CavernFossils.generate(this.world, this.rand, chunkPos, DEADBLOOD_LEVEL, CAVE_TOP_Y, chunkBiome.fossilMultiplier);

        MinecraftForge.EVENT_BUS.post(new DecorateBiomeEvent.Pre(this.world, this.rand, forgeChunkPos));
        this.decorateFloorsAndCeilings(chunkPos);
        //After decorating: the buildings are mostly Fortified Bone, like the terrain, so they'd get trees and bushes otherwise
        ColonyBuildings.generate(this.world, this.rand, chunkPos, CAVE_TOP_Y + CAVE_TRANSITION_HEIGHT, chunkBiome.colonyBuildingMultiplier);
        SourceFeatures.generate(this.world, this.rand, chunkPos, chunkBiome, CAVE_TOP_Y);
        MinecraftForge.EVENT_BUS.post(new DecorateBiomeEvent.Post(this.world, this.rand, forgeChunkPos));

        ForgeEventFactory.onChunkPopulate(false, this, this.world, this.rand, cx, cz, false);
        BlockFalling.fallInstantly = false;
    }

    /**
     * Decorates every floor and ceiling of the terrain the way SRP decorates blocks it infests in the overworld.
     * Each terrain block with air above rolls {@link ParasiteEventWorld#spawnGenFeatureParasite} (trees, flowers,
     * spines, balls, mouths, bushes, with the chances from SRP's world config), and each terrain block with air below
     * can get hanging bines from {@link ParasiteEventWorld#spawnGenRoofParasite}.
     * Like vanilla decoration, this covers the 16x16 area offset by 8, so features stay inside the populated chunks.
     *
     * @param chunkPos block position of the chunk's corner (y = 0)
     */
    private void decorateFloorsAndCeilings(BlockPos chunkPos) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int yMax = HEIGHT_CELLS * 8 - 1;

        for (int x = 8; x < 24; ++x) for (int z = 8; z < 24; ++z) {
            int worldX = chunkPos.getX() + x;
            int worldZ = chunkPos.getZ() + z;
            SourceBiomes.Settings biome = SourceBiomes.settings(this.world.getBiome(pos.setPos(worldX, 0, worldZ)));
            boolean airAbove = this.world.isAirBlock(pos.setPos(worldX, yMax, worldZ));

            for (int y = yMax - 1; y > 0; --y) {
                IBlockState state = this.world.getBlockState(pos.setPos(worldX, y, worldZ));
                boolean air = state.getMaterial() == Material.AIR;

                if (isTerrainBlock(state)) {
                    if (airAbove) {
                        double chance = (y >= CAVE_TOP_Y ? SURFACE_FLOOR_FEATURE_CHANCE : CAVERN_FLOOR_FEATURE_CHANCE) * biome.featureChance;
                        if (this.rand.nextDouble() < chance) {
                            BlockPos floor = new BlockPos(worldX, y + 1, worldZ);
                            ParasiteEventWorld.spawnGenFeatureParasite(this.world, floor, this.rand);
                            //SRP already rolled its own Big Ball chance once, this adds the rest of the multiplier
                            if (this.rand.nextDouble() < (ConfigHandler.tweaks.sourcedim.portals.bigBallMultiplier - 1.0D) * SRPConfigWorld.biomeBigBall)
                                new WorldGenParasiteBigBall(false).generate(this.world, this.rand, floor);
                        }
                        decorateFloorForBiome(biome, new BlockPos(worldX, y + 1, worldZ));
                    }
                    if (this.world.isAirBlock(pos.setPos(worldX, y - 1, worldZ))) {
                        if (this.rand.nextDouble() < biome.bineChance)
                            ParasiteEventWorld.spawnGenRoofParasite(this.world, new BlockPos(worldX, y - 1, worldZ), this.rand);
                        else decorateCeilingForBiome(biome, new BlockPos(worldX, y - 1, worldZ));
                    }
                }

                airAbove = air;
            }
        }
    }

    /** Extra things on a free floor spot, depending on the biome: glowing eye bushes, sacs and cysts. */
    private void decorateFloorForBiome(SourceBiomes.Settings biome, BlockPos pos) {
        if (!this.world.isAirBlock(pos)) return;
        if (this.rand.nextDouble() < biome.eyeBushChance)
            this.world.setBlockState(pos, SRPBlocks.ParasiteBush.getDefaultState().withProperty(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.EYE), 2);
        else if (this.rand.nextDouble() < biome.canisterChance)
            this.world.setBlockState(pos, SourceBlocks.randomCanister(this.rand, false), 2);
    }

    /** Extra things hanging under a ceiling, depending on the biome: sacs. Cysts fall off ceilings, so no cysts. */
    private void decorateCeilingForBiome(SourceBiomes.Settings biome, BlockPos pos) {
        if (this.rand.nextDouble() < biome.canisterChance) {
            this.world.setBlockState(pos, SourceBlocks.randomCanister(this.rand, true), 2);
        }
    }

    /**
     * Only the generated terrain gets decorated, not features that were placed on it (like tree crowns) or the ruins.
     * The terrain only uses the default (bone) variant of rubble and colony stone, the ruins use other variants.
     */
    private static boolean isTerrainBlock(IBlockState state) {
        return state.getBlock() == SRPBlocks.ParasiteStain || state == PARABLOCK2 || state == SourceBlocks.COLONY_STONE;
    }

    /**
     * Places the deadblood lakes of one chunk. Cavern lakes start at a random air block below {@link #CAVE_TOP_Y},
     * surface lakes start right above the highest block of a random column. {@link WorldGenLakes} then sinks to
     * the floor below the start and digs the lake there. It skips spots where the lake wouldn't be closed off,
     * for example on a ledge.
     *
     * @param chunkPos block position of the chunk's corner (y = 0)
     */
    private void generateDeadbloodLakes(BlockPos chunkPos) {
        WorldGenLakes lakes = new WorldGenLakes(DEADBLOOD.getBlock());
        double multiplier = SourceBiomes.settings(this.world.getBiome(chunkPos.add(16, 0, 16))).lakeMultiplier;

        if (this.rand.nextDouble() < ConfigHandler.tweaks.sourcedim.structures.cavernLakeChance * multiplier) {
            int x = this.rand.nextInt(16) + 8;
            int z = this.rand.nextInt(16) + 8;
            for (int i = 0; i < CAVERN_LAKE_HEIGHT_TRIES; i++) {
                BlockPos start = chunkPos.add(x, DEADBLOOD_LEVEL + this.rand.nextInt(CAVE_TOP_Y - DEADBLOOD_LEVEL), z);
                if (this.world.isAirBlock(start)) {
                    lakes.generate(this.world, this.rand, start);
                    break;
                }
            }
        }

        if (this.rand.nextDouble() < ConfigHandler.tweaks.sourcedim.structures.surfaceLakeChance * multiplier) {
            int x = this.rand.nextInt(16) + 8;
            int z = this.rand.nextInt(16) + 8;
            BlockPos start = this.world.getHeight(chunkPos.add(x, 0, z));
            //Tears have no surface, the column ends in the caverns
            if (start.getY() > CAVE_TOP_Y) {
                lakes.generate(this.world, this.rand, start);
            }
        }
    }

    @Override public boolean generateStructures(Chunk chunkIn, int x, int z) {return false;}
	@Override @Nonnull public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {return this.world.getBiome(pos).getSpawnableList(creatureType);}
	@Override @Nullable public BlockPos getNearestStructurePos(World worldIn, String structureName, BlockPos position, boolean findUnexplored) {
        if ("Village".equals(structureName)) return this.villageGen.getNearestStructurePos(worldIn, position, findUnexplored);
        if ("Stronghold".equals(structureName)) return this.strongholdGen.getNearestStructurePos(worldIn, position, findUnexplored);
        return null;
    }
	@Override public boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {
        if ("Village".equals(structureName)) return this.villageGen.isInsideStructure(pos);
        if ("Stronghold".equals(structureName)) return this.strongholdGen.isInsideStructure(pos);
        return false;
    }
    @Override public void recreateStructures(Chunk chunkIn, int x, int z) {
        this.villageGen.generate(this.world, x, z, null);
        this.strongholdGen.generate(this.world, x, z, null);
    }

    private static class MapGenSourceCaves extends MapGenCaves {
        protected static final IBlockState BLK_DEADBLOOD = SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState();

        @Override
        //This only overrides lava with deadblood in caves below sea level
        protected void digBlock(ChunkPrimer data, int x, int y, int z, int chunkX, int chunkZ, boolean foundTop, IBlockState state, IBlockState up) {
            Biome biome = SRPBiomes.biomeInfested;
            IBlockState top = biome.topBlock;
            IBlockState filler = biome.fillerBlock;

            if (this.canReplaceBlock(state, up) || state.getBlock() == top.getBlock() || state.getBlock() == filler.getBlock()) {
                if (y - 1 < TUNNEL_DEADBLOOD_LEVEL)
                    data.setBlockState(x, y, z, BLK_DEADBLOOD);
                else {
                    data.setBlockState(x, y, z, BLK_AIR);
                    if (foundTop && data.getBlockState(x, y - 1, z).getBlock() == filler.getBlock())
                        data.setBlockState(x, y - 1, z, top.getBlock().getDefaultState());
                }
            }
        }
    }
}
