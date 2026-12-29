package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.block.IMetaName;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.MinecraftForge;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.Tags;
import srpmixins.compat.CompatUtil;
import srpmixins.compat.CotesiaCompat;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.event.BlockInfestationEvent;
import srpmixins.rules.BlockTransformationRule;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = true,
        name = ParaBiomeFixes.BIOME_SPREAD_PERFORMANCE_OVERHAUL
)
@MixinConfig.CompatHandling(modid = "srpcotesia", desired = false, reason = "Disable \"Biome Spread Performance Overhaul\"!", warnIngame = false)
public abstract class BiomeSpreadOverhaul {
    @Shadow(remap = false) public static void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand) {}
    @Shadow(remap = false) public static void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand) {}
    @Shadow(remap = false) public static int blockParasiteCount;

    @WrapMethod(method = "spreadBiomeBlockStain", remap = false)
    private static void srpmixins_spreadBiomeBlockStain(World worldIn, BlockPos startPos, Random rand, Operation<Void> original) {
        if(CompatUtil.cotesia.isLoaded()) if(CotesiaCompat.spreadBiomeInject(worldIn, startPos, rand)) return;

        if(ConfigHandler.fixes.parabiome.fixBiomeSpreadingLimit && blockParasiteCount > SRPConfig.BlockParasiteLimit) return;

        int convertedCount = 0;

        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (EnumFacing facing : EnumFacing.values()) {
            blockPos.setPos(startPos).move(facing);
            IBlockState state = worldIn.getBlockState(blockPos);
            Material material = state.getMaterial();
            if (material == Material.AIR) continue;

            Block block = state.getBlock();
            if (block instanceof IMetaName) continue;

            if (block.isWood(worldIn, blockPos) || block == SRPBlocks.InfestedStain) {
                ++convertedCount;
                worldIn.setBlockState(blockPos, SRPBlocks.ParasiteTrunk.getDefaultState());
                continue;
            }

            BlockTransformationRule rule = BlockTransformationRule.getFirstApplicableRule(material, block);
            if(rule == null) continue;
            BlockInfestationEvent event = new BlockInfestationEvent(worldIn, blockPos, state, rule.getResultState(), true, rule).setFacing(facing);
            boolean isCanceled = MinecraftForge.EVENT_BUS.post(event);
            if(event.isCanceledFully()) break;
            if(isCanceled) continue;
            if(event.getResultState() == null) continue;

            if(!rule.getSkipHardnessCheck() && srpmixins$blockIsBlacklistedForBiome(worldIn, blockPos, block, state)) continue;

            worldIn.setBlockState(blockPos, event.getResultState());
            if(event.generatesAbove) spawnGenFeatureParasite(worldIn, blockPos.up(), rand);
            if(event.generatesBelow) spawnGenRoofParasite(worldIn, blockPos.down(), rand);
            if(event.increasesPoints) ++convertedCount;
        }

        if (convertedCount != 0) {
            blockParasiteCount += convertedCount;

            if (SRPConfigSystems.useEvolution && !srpmixins$isSourceDimension(worldIn)){
                SRPSaveData data = SRPSaveDataInterface.get(worldIn, null, startPos, EnumSRPSaveDataMethod.ADD_POINTS);
                int lock = ConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase;
                int dimId = worldIn.provider.getDimension();
                int points = SRPConfigSystems.valueBlock * convertedCount;
                SRPSaveDataCombined.forEachSide(data, dimId, side ->
                        (lock < 0 || side.getEvolutionPhase(dimId) >= lock)
                        && side.setTotalKills(dimId, points, true, worldIn, true));
            }
        }
    }

    @Unique
    private static boolean srpmixins$isSourceDimension(World world) {
        return ConfigHandler.tweaks.sourcedim.isEnabled && SRPWorldProvider.isSourceDimension(world);
    }

    @Unique private static final Map<Block, Boolean> srpmixins$isBlockListed = new HashMap<>();

    @Unique
    private static boolean srpmixins$blockIsBlacklistedForBiome(World worldIn, BlockPos pos, Block block, IBlockState state) {
        float hardness = state.getBlockHardness(worldIn, pos);
        if(hardness < 0.0F || hardness > SRPConfigWorld.biomeBlockIMaxH) return true;

        if (!state.isFullCube() || block.isPassable(worldIn, pos) ||
                block instanceof BlockBreakable ||
                block instanceof BlockContainer ||
                block instanceof BlockHorizontal ||
                block instanceof BlockTNT ||
                block instanceof IPlantable) return true;

        if(CompatUtil.cotesia.isLoaded() && CotesiaCompat.isUncorruptible(block)) return true;

        else {
            Boolean cached = srpmixins$isBlockListed.get(block);
            if(cached != null) return cached != SRPConfigWorld.blockBBiomeListWhite;
            ResourceLocation loc = block.getRegistryName();
            if(loc == null) return SRPConfigWorld.blockBBiomeListWhite;
            String blockName = loc.toString();
            boolean isInList = Arrays.stream(SRPConfigWorld.blockBBiomeList).anyMatch(blockName::contains);
            srpmixins$isBlockListed.put(block, isInList);

            return isInList != SRPConfigWorld.blockBBiomeListWhite;
        }
    }

    @WrapMethod(method = "spreadBiomeBlockTrunk", remap = false)
    private static void srpmixins_spreadBiomeBlockTrunk(World worldIn, BlockPos startPos, Random rand, Operation<Void> original) {
        if(CompatUtil.cotesia.isLoaded()) if(CotesiaCompat.spreadBiomeInject(worldIn, startPos, rand)) return;

        int convertedCount = 0;
        for (BlockPos.MutableBlockPos blockPos : BlockPos.getAllInBoxMutable(startPos.add(-1, -1, -1), startPos.add(1,1,1))) {
            IBlockState lookingState = worldIn.getBlockState(blockPos);
            Block lookingBlock = lookingState.getBlock();
            if(lookingBlock instanceof IMetaName) continue;

            if (lookingBlock.isWood(worldIn, blockPos)) {
                BlockInfestationEvent event = new BlockInfestationEvent(worldIn, blockPos, lookingState, SRPBlocks.ParasiteTrunk.getDefaultState(), true, 0, false, false, true);
                boolean isCanceled = MinecraftForge.EVENT_BUS.post(event);
                if(event.isCanceledFully()) break;
                if(isCanceled) continue;
                if(event.getResultState() == null) continue;

                worldIn.setBlockState(blockPos, event.getResultState());
                if(event.increasesPoints) ++convertedCount;
            }
        }

        if(convertedCount != 0) {
            blockParasiteCount += convertedCount;
            if (SRPConfigSystems.useEvolution && !srpmixins$isSourceDimension(worldIn)) {
                SRPSaveData data = SRPSaveDataInterface.get(worldIn, null, startPos, EnumSRPSaveDataMethod.ADD_POINTS);
                int lock = ConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase;
                int dimId = worldIn.provider.getDimension();
                int points = SRPConfigSystems.valueBlock * convertedCount;
                SRPSaveDataCombined.forEachSide(data, dimId, side ->
                        (lock < 0 || side.getEvolutionPhase(dimId) >= lock)
                        && side.setTotalKills(dimId, points, true, worldIn, true));
            }
        }
    }
}