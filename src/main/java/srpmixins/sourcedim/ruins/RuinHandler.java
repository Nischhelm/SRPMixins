package srpmixins.sourcedim.ruins;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteTrunk;
import com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerVillager;
import com.dhanantry.scapeandrunparasites.world.biome.BiomeParasite;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPFluids;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.terraingen.BiomeEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.Tags;
import srpmixins.sourcedim.SourceBlocks;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Makes villages in the source dimension look eaten: builds them from parasite blocks and turns their villagers feral.
 * Registered on the terrain gen bus (village blocks) and the normal event bus (villagers) when the dimension is enabled.
 */
public class RuinHandler {

    /**
     * Vanilla chest loot table -> the source dimension's own table for it. Those only roll the vanilla table by default
     * (assets/srpmixins/loot_tables/chests/source), so they can be changed without touching the overworld's loot.
     */
    private static final Map<ResourceLocation, ResourceLocation> SOURCE_LOOT_TABLES = new HashMap<>();

    public static void registerLootTables() {
        for (ResourceLocation vanilla : new ResourceLocation[]{LootTableList.CHESTS_VILLAGE_BLACKSMITH,
                LootTableList.CHESTS_STRONGHOLD_CORRIDOR, LootTableList.CHESTS_STRONGHOLD_CROSSING, LootTableList.CHESTS_STRONGHOLD_LIBRARY}) {
            String name = vanilla.getPath().substring("chests/".length());
            SOURCE_LOOT_TABLES.put(vanilla, LootTableList.register(new ResourceLocation(Tags.MODID, "chests/source/" + name)));
        }
    }

    /** Points a chest a ruin placed at its source dimension loot table, if there is one. */
    public static void swapLootTable(World world, BlockPos pos, Random rand) {
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityLockableLoot)) return;
        TileEntityLockableLoot chest = (TileEntityLockableLoot) tile;
        ResourceLocation table = chest.getLootTable() == null ? null : SOURCE_LOOT_TABLES.get(chest.getLootTable());
        if (table != null) chest.setLootTable(table, rand.nextLong());
    }

    /**
     * Swaps the blocks of villages in the parasite biome. Vanilla never builds villages in that biome, so this only
     * hits the source dimension's villages (see {@link ParasiteVillageGen}).
     */
    @SubscribeEvent
    public void onVillageBlock(BiomeEvent.GetVillageBlockID event) {
        if (!(event.getBiome() instanceof BiomeParasite)) return;
        IBlockState replacement = getRuinBlock(event.getOriginal());
        if (replacement == null) return;
        event.setReplacement(replacement);
        event.setResult(Event.Result.DENY);
    }

    /**
     * What a vanilla village block turns into in a ruin, or null to keep it.
     * Used for the blocks villages ask Forge about and, in {@link ParasiteVillageGen#decay}, for everything else they
     * place directly (farmland, bookshelves, crafting tables, pressure plates, ...). Strongholds don't ask Forge at all,
     * {@link ParasiteStrongholdGen} swaps all their blocks with this.
     */
    @Nullable
    public static IBlockState getRuinBlock(IBlockState original) {
        Block block = original.getBlock();
        Material material = original.getMaterial();

        if (block == Blocks.COBBLESTONE || block == Blocks.MOSSY_COBBLESTONE || block == Blocks.STONE || block == Blocks.SANDSTONE)
            return rubble(BlockParasiteRubble.EnumType.STONE);
        if (block == Blocks.STONEBRICK || block == Blocks.BRICK_BLOCK || block == Blocks.MONSTER_EGG)
            return rubble(BlockParasiteRubble.EnumType.BRICKS);
        if (block == Blocks.PLANKS || block == Blocks.BOOKSHELF || block == Blocks.CRAFTING_TABLE)
            return rubble(BlockParasiteRubble.EnumType.WOOD);
        if (block == Blocks.FURNACE || block == Blocks.LIT_FURNACE)
            return rubble(BlockParasiteRubble.EnumType.STONE);
        if (block == Blocks.WOOL)
            return rubble(BlockParasiteRubble.EnumType.FLESH);
        if (block == Blocks.HAY_BLOCK)
            return SourceBlocks.FLESH;
        if (material == Material.LAVA)
            return rubble(BlockParasiteRubble.EnumType.OBSIDIAN);
        if (block instanceof BlockSlab && block != SRPBlocks.ParasiteRubbleSlabHalf && block != SRPBlocks.ParasiteRubbleSlabDouble) {
            if (((BlockSlab) block).isDouble())
                return rubble(material == Material.WOOD ? BlockParasiteRubble.EnumType.WOOD : BlockParasiteRubble.EnumType.STONE);
            return SRPBlocks.ParasiteRubbleSlabHalf.getDefaultState().withProperty(BlockSlab.HALF, original.getValue(BlockSlab.HALF));
        }
        if (block == Blocks.LOG || block == Blocks.LOG2)
            return SRPBlocks.ParasiteTrunk.getDefaultState().withProperty(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE);
        if (block instanceof BlockStairs) {
            Block stairs = original.getMaterial() == Material.WOOD ? SRPBlocks.ParasiteStainFleshStair : SRPBlocks.ParasiteRubbleBoneStair;
            return stairs.getDefaultState()
                    .withProperty(BlockStairs.FACING, original.getValue(BlockStairs.FACING))
                    .withProperty(BlockStairs.HALF, original.getValue(BlockStairs.HALF))
                    .withProperty(BlockStairs.SHAPE, original.getValue(BlockStairs.SHAPE));
        }
        if (block instanceof BlockFence)
            return SRPBlocks.ParasiteThin.getDefaultState();
        if (block == Blocks.GLASS || block == Blocks.GLASS_PANE || block == Blocks.IRON_BARS || block == Blocks.TORCH
                || block instanceof BlockBasePressurePlate || block instanceof BlockButton || block instanceof BlockLever
                || block instanceof BlockFlowerPot)
            return Blocks.AIR.getDefaultState();
        if (material == Material.WATER)
            return SRPFluids.DEADBLOOD_FLUID.getBlock().getDefaultState();
        if (block == Blocks.GRAVEL || block == Blocks.GRASS_PATH || block == Blocks.FARMLAND)
            return SourceBlocks.MUD;
        if (block == Blocks.GRASS || block == Blocks.DIRT)
            return SourceBlocks.STAIN; //Hivesoil
        return null;
    }

    private static IBlockState rubble(BlockParasiteRubble.EnumType type) {
        return SRPBlocks.ParasiteRubble.getDefaultState().withProperty(BlockParasiteRubble.VARIANT, type);
    }

    /** Villagers in the source dimension (the ones villages spawn) get replaced with feral villagers. */
    @SubscribeEvent
    public void onVillagerJoin(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        World world = event.getWorld();
        if (world.isRemote || entity.getClass() != EntityVillager.class || !SRPWorldProvider.isSourceDimension(world)) return;

        event.setCanceled(true);
        if (!SRPConfigMobs.fervillagerEnabled) return;

        EntityFerVillager feral = new EntityFerVillager(world);
        feral.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, 0.0F);
        feral.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(feral)), null);
        world.spawnEntity(feral);
    }
}
