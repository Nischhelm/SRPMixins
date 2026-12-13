package srpmixins.sourcedim.ruins;

import srpmixins.sourcedim.SourceBlocks;
import srpmixins.config.ConfigHandler;

import com.dhanantry.scapeandrunparasites.block.BlockBase;
import com.dhanantry.scapeandrunparasites.block.BlockGore;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteBush;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

import java.util.Random;

/**
 * Vanilla villages for the surface of the source dimension, as half-digested ruins of the world the parasites ate.
 * <p>
 * The village gets built from parasite blocks (see {@link RuinHandler#onVillageBlock}), its villagers turn into feral
 * villagers ({@link RuinHandler#onVillagerJoin}) and {@link #decay} eats holes into it afterwards, more the higher up.
 */
public class ParasiteVillageGen extends MapGenVillage {

    /** Villages are this many chunks apart on average. Vanilla uses 32. Has to be more than 8. */
    private static int villageDistance() {
        return Math.max(MIN_SEPARATION + 1, ConfigHandler.tweaks.sourcedim.structures.villageDistance);
    }
    private static final int MIN_SEPARATION = 8;
    /** Own seed, so the villages don't line up with the overworld's. */
    private static final int SEED = 14357617;

    /** Decay chance never goes above this, so some of every roof is left. */
    private static final double DECAY_MAX_CHANCE = 0.85D;

    /**
     * Chance for each free spot on a village block (floors, roads, roofs) to get a glowing eye bush, so ruins stand out
     * in the dark. The rest of the surface gets them through the normal decoration, a lot rarer.
     */
    private static final double EYE_BUSH_CHANCE = 0.06D;

    /** How far below a building the foundation swapping looks for vanilla blocks. */
    private static final int FOUNDATION_SEARCH_DEPTH = 32;

    /** Share of the stone rubble that gets turned into loose stone debris. */
    private static final double STONE_DEBRIS_CHANCE = 0.25D;

    @Override
    protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
        //Same spacing as vanilla, but without the biome check (the whole dimension is parasite biome)
        int villageDistance = villageDistance();
        int x = chunkX < 0 ? chunkX - villageDistance + 1 : chunkX;
        int z = chunkZ < 0 ? chunkZ - villageDistance + 1 : chunkZ;
        int regionX = x / villageDistance;
        int regionZ = z / villageDistance;
        Random random = this.world.setRandomSeed(regionX, regionZ, SEED);
        int villageX = regionX * villageDistance + random.nextInt(villageDistance - MIN_SEPARATION);
        int villageZ = regionZ * villageDistance + random.nextInt(villageDistance - MIN_SEPARATION);
        return chunkX == villageX && chunkZ == villageZ;
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        return new MapGenVillage.Start(this.world, this.rand, chunkX, chunkZ, 0);
    }

    @Override
    public BlockPos getNearestStructurePos(World world, BlockPos pos, boolean findUnexplored) {
        this.world = world;
        return findNearestStructurePosBySpacing(world, this, pos, villageDistance(), MIN_SEPARATION, SEED, false, 100, findUnexplored);
    }

    /**
     * Eats away at the village blocks in the area that just got populated (the usual 16x16 area offset by 8).
     * First turns leftover vanilla blocks into ruin blocks ({@link RuinHandler#getRuinBlock}).
     * Doors, crops, torches, carpets, panes and flowers always go. Building blocks go by chance, rising with
     * the height above the bottom of their building.
     */
    public void decay(World world, Random rand, ChunkPos chunk) {
        StructureBoundingBox area = new StructureBoundingBox(chunk.getXStart() + 8, 1, chunk.getZStart() + 8, chunk.getXStart() + 23, 255, chunk.getZStart() + 23);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        IBlockState air = Blocks.AIR.getDefaultState();
        IBlockState stoneDebris = SRPBlocks.ParasiteRubble.getDefaultState().withProperty(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.STONEDEBRIS);

        for (StructureStart start : this.structureMap.values()) {
            if (!start.isSizeableStructure() || !start.getBoundingBox().intersectsWith(area.minX - 1, area.minZ - 1, area.maxX + 1, area.maxZ + 1)) continue;

            for (StructureComponent component : start.getComponents()) {
                StructureBoundingBox box = component.getBoundingBox();
                //Extended by one for the wall torches, the loops below clip to the box where needed
                if (!box.intersectsWith(area.minX - 1, area.minZ - 1, area.maxX + 1, area.maxZ + 1)) continue;

                for (int x = Math.max(box.minX, area.minX); x <= Math.min(box.maxX, area.maxX); x++)
                    for (int z = Math.max(box.minZ, area.minZ); z <= Math.min(box.maxZ, area.maxZ); z++)
                        for (int y = box.minY; y <= box.maxY; y++) {
                            IBlockState state = world.getBlockState(pos.setPos(x, y, z));
                            //Blocks the village placed without asking Forge (farmland, bookshelves, ...) get swapped here
                            IBlockState ruinState = RuinHandler.getRuinBlock(state);
                            if (ruinState != null && ruinState != state) {
                                world.setBlockState(pos, ruinState, 2);
                                state = ruinState;
                            }
                            Block block = state.getBlock();
                            if (block == Blocks.CHEST) RuinHandler.swapLootTable(world, pos, rand);

                            if (alwaysRemoved(block)) {
                                world.setBlockState(pos, air, 2);
                                continue;
                            }
                            if (!isBuildingBlock(state)) continue;

                            double chance = Math.min(DECAY_MAX_CHANCE, ConfigHandler.tweaks.sourcedim.structures.villageDecay + ConfigHandler.tweaks.sourcedim.structures.villageDecayPerHeight * (y - box.minY));
                            if (rand.nextDouble() < chance) {
                                world.setBlockState(pos, air, 2);
                            } else if (block == SRPBlocks.ParasiteRubble && state.getValue(BlockParasiteRubble.VARIANT) == BlockParasiteRubble.EnumType.STONE
                                    && rand.nextDouble() < STONE_DEBRIS_CHANCE) {
                                world.setBlockState(pos, stoneDebris, 2);
                            }
                        }

                //Torches on outer walls sit one block outside the building's box
                for (int x = Math.max(box.minX - 1, area.minX); x <= Math.min(box.maxX + 1, area.maxX); x++)
                    for (int z = Math.max(box.minZ - 1, area.minZ); z <= Math.min(box.maxZ + 1, area.maxZ); z++)
                        for (int y = box.minY; y <= box.maxY; y++)
                            if (world.getBlockState(pos.setPos(x, y, z)).getBlock() instanceof BlockTorch) world.setBlockState(pos, air, 2);

                //Foundations: villages fill the space under their buildings down to the ground (cobblestone, dirt),
                //below the building's bounding box. Swap those too, until reaching something that isn't a village block.
                for (int x = Math.max(box.minX, area.minX); x <= Math.min(box.maxX, area.maxX); x++)
                    for (int z = Math.max(box.minZ, area.minZ); z <= Math.min(box.maxZ, area.maxZ); z++)
                        for (int y = box.minY - 1; y > Math.max(0, box.minY - FOUNDATION_SEARCH_DEPTH); y--) {
                            IBlockState state = world.getBlockState(pos.setPos(x, y, z));
                            IBlockState ruinState = RuinHandler.getRuinBlock(state);
                            if (ruinState == null) break;
                            if (ruinState != state) world.setBlockState(pos, ruinState, 2);
                        }

                placeEyeBushes(world, rand, box, area);
            }
        }
    }

    /** Eye bushes on the free spots of a ruin's building, within the populated area. */
    static void placeEyeBushes(World world, Random rand, StructureBoundingBox box, StructureBoundingBox area) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        IBlockState eyeBush = SRPBlocks.ParasiteBush.getDefaultState().withProperty(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.EYE);
        for (int x = Math.max(box.minX, area.minX); x <= Math.min(box.maxX, area.maxX); x++)
            for (int z = Math.max(box.minZ, area.minZ); z <= Math.min(box.maxZ, area.maxZ); z++)
                for (int y = box.minY; y <= box.maxY + 1; y++) {
                    if (rand.nextDouble() >= EYE_BUSH_CHANCE || !world.isAirBlock(pos.setPos(x, y, z))) continue;
                    IBlockState below = world.getBlockState(pos.down());
                    //Eye bushes only stay on full SRP blocks
                    if (below.getBlock() instanceof BlockBase && below.isFullCube())
                        world.setBlockState(pos, eyeBush, 2);
                }
    }

    static boolean alwaysRemoved(Block block) {
        if (block == SRPBlocks.ParasiteBush || block instanceof BlockGore) return false;
        return block instanceof BlockDoor || block instanceof BlockTorch || block instanceof BlockCarpet
                || block instanceof BlockPane || block instanceof BlockBush;
    }

    /** The blocks ruins get built from here (see RuinHandler), plus some furniture. Chests are kept, they hold the loot. */
    static boolean isBuildingBlock(IBlockState state) {
        Block block = state.getBlock();
        if (block == SRPBlocks.ParasiteRubble) return state.getValue(BlockParasiteRubble.VARIANT) != BlockParasiteRubble.EnumType.BONE;
        return block == SRPBlocks.ParasiteTrunk || block == SRPBlocks.ParasiteThin
                || block == SRPBlocks.ParasiteRubbleBoneStair || block == SRPBlocks.ParasiteStainFleshStair
                || block == SourceBlocks.RUBBLE_SLAB_HALF || block == Blocks.LADDER;
    }
}
