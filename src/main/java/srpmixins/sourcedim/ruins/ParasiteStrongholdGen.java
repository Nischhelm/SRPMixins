package srpmixins.sourcedim.ruins;

import srpmixins.config.ConfigHandler;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;

import java.util.Random;

/**
 * Vanilla strongholds for the source dimension, starting in the crust just below the surface and reaching down
 * into the caverns, with a lot more stairs than vanilla (see StrongholdStairsMixin).
 * <p>
 * Everything is swapped to parasite blocks with {@link RuinHandler#getRuinBlock}, holes get eaten into it and the
 * silverfish spawner spawns buglins.
 * Its end portal is always open (see FilledStrongholdPortalMixin).
 */
public class ParasiteStrongholdGen extends MapGenStructure {

    /** Strongholds are this many chunks apart on average. Has to be more than {@link #MIN_SEPARATION}. */
    private static int strongholdDistance() {
        return Math.max(MIN_SEPARATION + 1, ConfigHandler.tweaks.sourcedim.structures.strongholdDistance);
    }
    private static final int MIN_SEPARATION = 16;
    /** Own seed, so the strongholds don't line up with the villages. */
    private static final int SEED = 10387313;

    /** Spawns in the portal room instead of silverfish */
    private static final ResourceLocation SPAWNER_MOB = new ResourceLocation("srparasites", "buglin");

    /** Weight of both stair pieces while building a stronghold here. Vanilla uses 5, out of 145 for all pieces. */
    public static final int STAIRS_WEIGHT = 60;
    /** How often each of the stair pieces can be used in one stronghold. Vanilla uses 5. */
    public static final int STAIRS_LIMIT = 20;

    /** Strongholds reaching further down than this get rerolled, so they stay above the deadblood and the bedrock. */
    private static final int MIN_BOTTOM_Y = 20;
    /** After this many rerolls for depth, any stronghold with a portal room is taken. */
    private static final int MAX_DEPTH_REROLLS = 20;

    private static boolean building = false;

    /** Whether a source dimension stronghold is getting laid out right now */
    public static boolean isBuilding() {
        return building;
    }

    /** The top of a stronghold ends up between these y, just below the surface. */
    private final int topMinY;
    private final int topMaxY;

    public ParasiteStrongholdGen(int topMinY, int topMaxY) {
        this.topMinY = topMinY;
        this.topMaxY = topMaxY;
    }

    @Override
    public String getStructureName() {
        return "Stronghold";
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
        int distance = strongholdDistance();
        int x = chunkX < 0 ? chunkX - distance + 1 : chunkX;
        int z = chunkZ < 0 ? chunkZ - distance + 1 : chunkZ;
        int regionX = x / distance;
        int regionZ = z / distance;
        Random random = this.world.setRandomSeed(regionX, regionZ, SEED);
        int strongholdX = regionX * distance + random.nextInt(distance - MIN_SEPARATION);
        int strongholdZ = regionZ * distance + random.nextInt(distance - MIN_SEPARATION);
        return chunkX == strongholdX && chunkZ == strongholdZ;
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        int top = this.topMinY + this.rand.nextInt(this.topMaxY - this.topMinY + 1);

        //Like vanilla, retry until there is a portal room. Also retry if it would reach too far down.
        MapGenStronghold.Start start;
        int rerolls = 0;
        building = true;
        try {
            do {
                start = new MapGenStronghold.Start(this.world, this.rand, chunkX, chunkZ);
            } while (start.getComponents().isEmpty() || ((StructureStrongholdPieces.Stairs2) start.getComponents().get(0)).strongholdPortalRoom == null
                    || (top - start.getBoundingBox().getYSize() < MIN_BOTTOM_Y && rerolls++ < MAX_DEPTH_REROLLS));
        } finally {
            building = false;
            //Puts the vanilla weights back for the next stronghold somewhere else
            StructureStrongholdPieces.prepareStructurePieces();
        }

        int offset = top - start.getBoundingBox().maxY;
        start.getBoundingBox().offset(0, offset, 0);
        for (StructureComponent component : start.getComponents()) component.offset(0, offset, 0);
        return start;
    }

    @Override
    public BlockPos getNearestStructurePos(World world, BlockPos pos, boolean findUnexplored) {
        this.world = world;
        return findNearestStructurePosBySpacing(world, this, pos, strongholdDistance(), MIN_SEPARATION, SEED, false, 100, findUnexplored);
    }

    /**
     * Builds the strongholds in the area that is getting populated (the usual 16x16 area offset by 8) and eats at them.
     * Returns whether there was any.
     */
    public boolean generateRuin(World world, Random rand, ChunkPos chunk) {
        if (!this.generateStructure(world, rand, chunk)) return false;

        StructureBoundingBox area = new StructureBoundingBox(chunk.getXStart() + 8, 1, chunk.getZStart() + 8, chunk.getXStart() + 23, 255, chunk.getZStart() + 23);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        IBlockState air = Blocks.AIR.getDefaultState();
        double decay = ConfigHandler.tweaks.sourcedim.structures.strongholdDecay;
        for (StructureStart start : this.structureMap.values()) {
            if (!start.isSizeableStructure() || !start.getBoundingBox().intersectsWith(area)) continue;
            for (StructureComponent component : start.getComponents()) {
                StructureBoundingBox box = component.getBoundingBox();
                if (!box.intersectsWith(area)) continue;

                for (int x = Math.max(box.minX, area.minX); x <= Math.min(box.maxX, area.maxX); x++)
                    for (int z = Math.max(box.minZ, area.minZ); z <= Math.min(box.maxZ, area.maxZ); z++)
                        for (int y = box.minY; y <= box.maxY; y++) {
                            IBlockState state = world.getBlockState(pos.setPos(x, y, z));
                            IBlockState ruinState = RuinHandler.getRuinBlock(state);
                            if (ruinState != null && ruinState != state) {
                                world.setBlockState(pos, ruinState, 2);
                                state = ruinState;
                            }
                            Block block = state.getBlock();

                            if (ParasiteVillageGen.alwaysRemoved(block)) world.setBlockState(pos, air, 2);
                            else if (ParasiteVillageGen.isBuildingBlock(state) && rand.nextDouble() < decay) world.setBlockState(pos, air, 2);
                            else if (block == Blocks.MOB_SPAWNER) replaceSpawnerMob(world, pos);
                            else if (block == Blocks.CHEST) RuinHandler.swapLootTable(world, pos, rand);
                        }
                ParasiteVillageGen.placeEyeBushes(world, rand, box, area);
            }
        }
        return true;
    }

    private static void replaceSpawnerMob(World world, BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityMobSpawner) ((TileEntityMobSpawner) tile).getSpawnerBaseLogic().setEntityId(SPAWNER_MOB);
    }
}
