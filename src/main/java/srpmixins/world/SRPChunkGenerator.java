package srpmixins.world;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteBush;
import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPFluids;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.gen.feature.*;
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
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.terraingen.*;
import net.minecraftforge.fml.common.eventhandler.Event;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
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
     * Sea level of the dimension. It isn't a real sea. It's the reference height for the rubble band
     * ({@link #RUBBLE_MIN_Y}/{@link #RUBBLE_MAX_Y}) and for where cleared surface blocks turn into deadblood
     * instead of air.
     */
    private static int SEA_LEVEL = 63;

    /** Every empty block below this y becomes deadblood, making the deadblood sea at the bottom. The nether uses 32 (lava). */
    private static int DEADBLOOD_LEVEL = SEA_LEVEL / 2 + 1;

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
     * How many noise cells at the bottom and top get pushed towards solid. That's 32 blocks each with the default of 4.
     * The push grows cubically towards the edge, which makes the solid floor and ceiling.
     */
    private static double EDGE_SOLID_CELLS = 4.0D;

    /** Strength of the floor/ceiling push. The outermost cell gets {@code EDGE_SOLID_STRENGTH * EDGE_SOLID_CELLS³} extra density. */
    private static double EDGE_SOLID_STRENGTH = 10.0D;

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

    private double[] densityField;

    private double[] slowsandNoise = new double[256];
    private double[] depthBuffer = new double[256];
    private NoiseGeneratorOctaves slowsandGravelNoiseGen;
    private NoiseGeneratorOctaves parablockExculsivityNoiseGen;
    private MapGenBase genCaves = new MapGenSourceCaves();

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
        worldIn.setSeaLevel(SEA_LEVEL);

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
    }

    @Override @Nonnull
    public Chunk generateChunk(int x, int z) {
        this.rand.setSeed((long) x * 341873128712L + (long) z * 132897987541L);
        ChunkPrimer chunkprimer = new ChunkPrimer();
        this.fillTerrainFromDensity(x, z, chunkprimer);
        this.buildSurfaces(x, z, chunkprimer);
        this.genCaves.generate(this.world, x, z, chunkprimer);

        Chunk chunk = new Chunk(this.world, chunkprimer, x, z);

        Arrays.fill(chunk.getBiomeArray(), (byte) Biome.getIdForBiome(SRPBiomes.biomeInfested));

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
     * offset, which stacks the caverns in layers and makes the floor and ceiling solid. The top {@link #TOP_FADE_CELLS}
     * cells fade towards {@link #TOP_FADE_DENSITY}.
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
        int unrolled_idx = 0;
        double[] verticalOffsets = new double[sizeY];

        for (int bigy = 0; bigy < sizeY; ++bigy) {
            verticalOffsets[bigy] = Math.cos((double) bigy * Math.PI * (2.0D * LAYER_WAVE_COUNT) / (double) sizeY) * LAYER_STRENGTH;
            double distToEdge = bigy;

            if (bigy > sizeY / 2) {
                distToEdge = sizeY - 1 - bigy;
            }

            if (distToEdge < EDGE_SOLID_CELLS) {
                distToEdge = EDGE_SOLID_CELLS - distToEdge;
                verticalOffsets[bigy] -= distToEdge * distToEdge * distToEdge * EDGE_SOLID_STRENGTH;
            }
        }

        for (int bigx = 0; bigx < sizeX; ++bigx) for (int bigz = 0; bigz < sizeZ; ++bigz) {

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

                density -= verticalOffset;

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
        int yAboveSeaLevel = this.world.getSeaLevel() + 1;
        this.slowsandNoise = this.slowsandGravelNoiseGen.generateNoiseOctaves(this.slowsandNoise, cx * 16, cz * 16, 0, 16, 16, 1, RUBBLE_NOISE_SCALE, RUBBLE_NOISE_SCALE, 1.0D);
        this.depthBuffer = this.parablockExculsivityNoiseGen.generateNoiseOctaves(this.depthBuffer, cx * 16, cz * 16, 0, 16, 16, 1, SURFACE_DEPTH_NOISE_SCALE, SURFACE_DEPTH_NOISE_SCALE, SURFACE_DEPTH_NOISE_SCALE);

        for (int z = 0; z < 16; ++z) for (int x = 0; x < 16; ++x) {
            boolean shouldPlaceOtherBlock = this.slowsandNoise[z + x * 16] + this.rand.nextDouble() * RUBBLE_RANDOM_BIAS > 0.0D;
            int l = (int) (this.depthBuffer[z + x * 16] / SURFACE_DEPTH_NOISE_DIVISOR + SURFACE_DEPTH_BASE + this.rand.nextDouble() * 0.25D);
            int i1 = -1;
            IBlockState iblockstate = PARABLOCK;
            IBlockState iblockstate1 = PARABLOCK;

            int yMax = HEIGHT_CELLS * 8 - 1;
            for (int y = yMax; y >= 0; --y) {
                if (y >= yMax - this.rand.nextInt(BEDROCK_MAX_THICKNESS) || y <= this.rand.nextInt(BEDROCK_MAX_THICKNESS)) {
                    //Bedrock above and below
                    primer.setBlockState(x, y, z, BEDROCK);
                } else {
                    IBlockState primerState = primer.getBlockState(x, y, z);
                    primer.setBlockState(x,y,z, primerState);

                    if (primerState.getMaterial() != Material.AIR) {
                        if (primerState.getBlock() == SRPBlocks.ParasiteStain) {
                            if (i1 == -1) {
                                if (l <= 0) {
                                    iblockstate = AIR;
                                    iblockstate1 = PARABLOCK;
                                } else if (y >= RUBBLE_MIN_Y && y <= RUBBLE_MAX_Y) {
                                    iblockstate = PARABLOCK;
                                    iblockstate1 = PARABLOCK;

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

        int worldX = cx * 16;
        int worldZ = cz * 16;
        BlockPos chunkPos = new BlockPos(worldX, 0, worldZ);
        ChunkPos forgeChunkPos = new ChunkPos(cx, cz);

        MinecraftForge.EVENT_BUS.post(new DecorateBiomeEvent.Pre(this.world, this.rand, forgeChunkPos));

        // PARASITE EVENT WORLD FEATURES - Using SRPConfigWorld default values
        // These are rare, large features. Spawn many attempts per chunk at random heights.
        for (int attempt = 0; attempt < 100; attempt++) {
            int x = this.rand.nextInt(16) + 8;
            int z = this.rand.nextInt(16) + 8;
            int y = this.rand.nextInt(190) + 10; // Y: 10-200
            BlockPos startPos = chunkPos.add(x, y, z);

            // Find solid ground below the random position (max 30 blocks down)
            BlockPos groundPos = findGroundBelow(startPos, 30);
            if (groundPos == null) continue; // No solid ground found, skip this attempt

            // TREES - 0.15% chance per attempt
            if (this.rand.nextDouble() < SRPConfigWorld.biomeTree) {
                WorldGenAbstractTree tree;
                if (this.rand.nextDouble() < 0.2) {
                    tree = new WorldGenParasiteTreeThin(false);
                } else {
                    tree = new WorldGenParasiteTree(false);
                }
                tree.setDecorationDefaults();
                tree.generate(this.world, this.rand, groundPos);
                continue;
            }

            // TALL FLOWERS - 0.1% chance per attempt
            if (this.rand.nextDouble() < SRPConfigWorld.biomeFlower) {
                new WorldGenParasiteTallFlower(false).generate(this.world, this.rand, groundPos);
                continue;
            }

            // SPINES - 0.05% chance per attempt
            if (this.rand.nextDouble() < SRPConfigWorld.biomeSpine) {
                new WorldGenParasiteSpine(false).generate(this.world, this.rand, groundPos);
                continue;
            }

            // TEN FLOWERS - 0.01% chance per attempt
            if (this.rand.nextDouble() < SRPConfigWorld.biomeTenflower) {
                new WorldGenParasiteTenFlower(false).generate(this.world, this.rand, groundPos);
                continue;
            }

            // BALLS - 0.007% chance per attempt
            if (this.rand.nextDouble() < SRPConfigWorld.biomeBall) {
                new WorldGenParasiteBall(false).generate(this.world, this.rand, groundPos);
                continue;
            }

            // BIG BALLS - 0.002% chance per attempt (bigMushroomsPerChunk=1 from decorator)
            if (this.rand.nextDouble() < SRPConfigWorld.biomeBigBall) {
                new WorldGenParasiteBigBall(false).generate(this.world, this.rand, groundPos);
                continue;
            }

            // MOUTHS - 0.03% chance per attempt
            if (this.rand.nextDouble() < SRPConfigWorld.biomeMouth) {
                new WorldGenParasiteMouth(false).generate(this.world, this.rand, groundPos);
                continue;
            }
        }

        // BIOME DECORATOR FEATURES - Small vegetation at random heights
        // These match BiomeInfestedPlain decorator settings

        // GRASS/ARC (15 per chunk) - grassPerChunk = 15
        if (TerrainGen.decorate(this.world, this.rand, forgeChunkPos, DecorateBiomeEvent.Decorate.EventType.GRASS)) {
            for (int i = 0; i < 15; i++) {
                int x = this.rand.nextInt(16) + 8;
                int z = this.rand.nextInt(16) + 8;
                int y = this.rand.nextInt(240) + 4; // Y: 4-244
                BlockPos startPos = chunkPos.add(x, y, z);
                BlockPos groundPos = findGroundBelow(startPos, 30);
                if (groundPos == null) continue;

                if (this.rand.nextInt(2) == 0) {
                    new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.POP, 2).generate(this.world, this.rand, groundPos);
                } else {
                    new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 1).generate(this.world, this.rand, groundPos);
                }
            }
        }

        // FLOWERS (4 per chunk) - flowersPerChunk = 4
        if (TerrainGen.decorate(this.world, this.rand, forgeChunkPos, DecorateBiomeEvent.Decorate.EventType.FLOWERS)) {
            for (int i = 0; i < 4; i++) {
                int x = this.rand.nextInt(16) + 8;
                int z = this.rand.nextInt(16) + 8;
                int y = this.rand.nextInt(240) + 4; // Y: 4-244
                BlockPos startPos = chunkPos.add(x, y, z);
                BlockPos groundPos = findGroundBelow(startPos, 30);
                if (groundPos == null) continue;

                new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 2).generate(this.world, this.rand, groundPos);
            }
        }

        // DEAD BUSH/ARC (2 per chunk) - deadBushPerChunk = 2
        if (TerrainGen.decorate(this.world, this.rand, forgeChunkPos, DecorateBiomeEvent.Decorate.EventType.DEAD_BUSH)) {
            for (int i = 0; i < 2; i++) {
                int x = this.rand.nextInt(16) + 8;
                int z = this.rand.nextInt(16) + 8;
                int y = this.rand.nextInt(240) + 4; // Y: 4-244
                BlockPos startPos = chunkPos.add(x, y, z);
                BlockPos groundPos = findGroundBelow(startPos, 30);
                if (groundPos == null) continue;

                new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 2).generate(this.world, this.rand, groundPos);
            }
        }

        // CACTUS/SPINE (15 per chunk) - cactiPerChunk = 15
        if (TerrainGen.decorate(this.world, this.rand, forgeChunkPos, DecorateBiomeEvent.Decorate.EventType.CACTUS)) {
            for (int i = 0; i < 15; i++) {
                int x = this.rand.nextInt(16) + 8;
                int z = this.rand.nextInt(16) + 8;
                int y = this.rand.nextInt(240) + 4; // Y: 4-244
                BlockPos startPos = chunkPos.add(x, y, z);
                BlockPos groundPos = findGroundBelow(startPos, 30);
                if (groundPos == null) continue;

                new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TENDRIL, 4).generate(this.world, this.rand, groundPos);
            }
        }

        MinecraftForge.EVENT_BUS.post(new DecorateBiomeEvent.Post(this.world, this.rand, forgeChunkPos));
        ForgeEventFactory.onChunkPopulate(false, this, this.world, this.rand, cx, cz, false);

        BlockFalling.fallInstantly = false;
    }

    /**
     * Finds the nearest solid ground below the given position, up to maxDistance blocks down.
     * Returns the position directly above the solid block, or null if no solid ground found.
     */
    @Nullable
    private BlockPos findGroundBelow(BlockPos startPos, int maxDistance) {
        for (int dy = 0; dy <= maxDistance; dy++) {
            BlockPos checkPos = startPos.down(dy);
            IBlockState stateBelow = this.world.getBlockState(checkPos);
            IBlockState stateAbove = this.world.getBlockState(checkPos.up());

            // Check if there's a solid block below and air/replaceable above
            if (stateBelow.getMaterial().isSolid() &&
                stateBelow.getMaterial() != Material.AIR &&
                (stateAbove.getMaterial() == Material.AIR || stateAbove.getBlock().isReplaceable(this.world, checkPos.up()))) {
                return checkPos.up(); // Return position above the solid block
            }
        }
        return null; // No solid ground found within range
    }

    @Override public boolean generateStructures(Chunk chunkIn, int x, int z) {return false;}
	@Override @Nonnull public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {return SRPBiomes.biomeInfested.getSpawnableList(creatureType);}
	@Override @Nullable public BlockPos getNearestStructurePos(World worldIn, String structureName, BlockPos position, boolean findUnexplored) {return null;}
	@Override public boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {return false;}
    @Override public void recreateStructures(Chunk chunkIn, int x, int z) {}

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
