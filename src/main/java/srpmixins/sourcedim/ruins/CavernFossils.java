package srpmixins.sourcedim.ruins;

import srpmixins.config.SRPMixinsConfigHandler;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.registry.ModBlocks;
import srpmixins.sourcedim.SourceWorldUtil;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.BlockRotationProcessor;
import net.minecraft.world.gen.structure.template.ITemplateProcessor;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

import java.util.Random;

/**
 * Bones of whatever lived in the world before the parasites ate it, using vanilla's fossil templates.
 * Spines come in one or two segments in a row (13 or 26 blocks long). Skulls are possible but turned off.
 * Built from bleached bone instead of vanilla bone blocks.
 * Everything sinks a bit into the cavern floor.
 */
public class CavernFossils {

    private static final String[] SKULLS = {"fossils/fossil_skull_01", "fossils/fossil_skull_02", "fossils/fossil_skull_03", "fossils/fossil_skull_04"};
    private static final String[] SPINES = {"fossils/fossil_spine_01", "fossils/fossil_spine_02", "fossils/fossil_spine_03", "fossils/fossil_spine_04"};
    /** All spine templates are 13 long. */
    private static final int SPINE_LENGTH = 13;

    /**
     * Chance for a fossil to be a spine instead of a skull. Vanilla's skulls are hollow boxes meant to be buried,
     * standing free in a cavern they just look like boxes, so only spines for now.
     */
    private static final double SPINE_CHANCE = 1.0D;

    /** Chance for a spine to get a second segment. */
    private static final double LONG_SPINE_CHANCE = 0.5D;

    /** Share of the bones that are there, like vanilla fossils (0.9). */
    private static final float INTEGRITY = 0.85F;

    /** How many tries to find a cavern floor. */
    private static final int FLOOR_TRIES = 8;

    /**
     * @param chunkCorner corner of the chunk being populated. Fossils stay inside this chunk and the ones at +x/+z,
     *                    which always exist while a chunk gets populated
     * @param minY lowest y to look for a floor
     * @param maxY highest y to look for a floor (the top of the caverns)
     * @param chanceMultiplier from the biome, see {@link srpmixins.sourcedim.biomes.SourceBiomes.Settings#fossilMultiplier}
     */
    public static void generate(World world, Random rand, BlockPos chunkCorner, int minY, int maxY, double chanceMultiplier) {
        if (rand.nextDouble() >= SRPMixinsConfigHandler.tweaks.sourcedim.structures.fossilChance * chanceMultiplier) return;
        MinecraftServer server = world.getMinecraftServer();
        if (server == null) return;
        TemplateManager templates = world.getSaveHandler().getStructureTemplateManager();

        boolean spine = rand.nextDouble() < SPINE_CHANCE;
        Template template = templates.get(server, new ResourceLocation("minecraft", spine
                ? SPINES[rand.nextInt(SPINES.length)]
                : SKULLS[rand.nextInt(SKULLS.length)]));
        if (template == null) return;

        int segments = spine && rand.nextDouble() < LONG_SPINE_CHANCE ? 2 : 1;
        Rotation rotation = Rotation.values()[rand.nextInt(Rotation.values().length)];
        PlacementSettings settings = new PlacementSettings().setRotation(rotation).setMirror(Mirror.NONE)
                .setIntegrity(INTEGRITY).setRandom(rand).setIgnoreEntities(true);

        //Size of the whole fossil after rotating, segments go along the template's length (z before rotating)
        BlockPos size = template.transformedSize(rotation);
        boolean alongX = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        int sizeX = size.getX() + (alongX ? (segments - 1) * SPINE_LENGTH : 0);
        int sizeZ = size.getZ() + (alongX ? 0 : (segments - 1) * SPINE_LENGTH);
        if (sizeX > 32 || sizeZ > 32) return;

        StructureBoundingBox area = new StructureBoundingBox(chunkCorner.getX(), 1, chunkCorner.getZ(), chunkCorner.getX() + 31, 255, chunkCorner.getZ() + 31);
        settings.setBoundingBox(area);

        for (int i = 0; i < FLOOR_TRIES; i++) {
            int minX = chunkCorner.getX() + rand.nextInt(32 - sizeX + 1);
            int minZ = chunkCorner.getZ() + rand.nextInt(32 - sizeZ + 1);
            BlockPos floor = SourceWorldUtil.findFloorBelow(world, minX + sizeX / 2, minY + rand.nextInt(maxY - minY), minZ + sizeZ / 2, minY);
            if (floor == null) continue;

            //Sink it 1-2 blocks into the floor
            int y = floor.getY() - 1 - rand.nextInt(2);
            for (int s = 0; s < segments; s++) {
                int segX = minX + (alongX ? s * SPINE_LENGTH : 0);
                int segZ = minZ + (alongX ? 0 : s * SPINE_LENGTH);
                BlockPos segmentCorner = new BlockPos(segX, y, segZ);
                //Templates rotate around their placement position, so shift it so the rotated template starts at the corner
                BlockPos placeAt = template.getZeroPositionWithTransform(segmentCorner, Mirror.NONE, rotation);
                template.addBlocksToWorld(world, placeAt, boneProcessor(placeAt, settings), settings, 2);
            }
            return;
        }
    }

    /**
     * Swaps vanilla bone blocks for bleached bone, which looks the same but the infestation leaves alone
     * (bone blocks would slowly turn into Hivestone). Runs vanilla's processor first, which handles integrity (the missing bones).
     */
    private static ITemplateProcessor boneProcessor(BlockPos placeAt, PlacementSettings settings) {
        ITemplateProcessor vanilla = new BlockRotationProcessor(placeAt, settings);
        IBlockState bleachedBone = ModBlocks.BLEACHED_BONE.getDefaultState();
        return (world, pos, info) -> {
            Template.BlockInfo kept = vanilla.processBlock(world, pos, info);
            if (kept == null || kept.blockState.getBlock() != Blocks.BONE_BLOCK) return kept;
            return new Template.BlockInfo(kept.pos, bleachedBone, kept.tileentityData);
        };
    }
}
