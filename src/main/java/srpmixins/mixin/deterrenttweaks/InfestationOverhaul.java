package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.block.BlockBase;
import com.dhanantry.scapeandrunparasites.block.BlockInfestedRubble;
import com.dhanantry.scapeandrunparasites.block.BlockInfestedStain;
import com.dhanantry.scapeandrunparasites.block.IMetaName;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.Tags;
import srpmixins.compat.CompatUtil;
import srpmixins.compat.CotesiaCompat;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.InfestationTweaks;
import srpmixins.event.BlockInfestationEvent;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.*;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationTweaks.DIR, defaultEnabled = true,
        name = InfestationTweaks.INFESTATION_PERFORMANCE_OVERHAUL
)
@MixinConfig.CompatHandling(modid = "srpcotesia", desired = false, reason = "Disable \"Infestation Performance Overhaul\"!", warnIngame = false)
public abstract class InfestationOverhaul {
    @Shadow(remap = false) public static void spawnGenFeatureInfested(World worldIn, BlockPos pos, Random rand) {}
    @Shadow(remap = false) public static void spawnGenRoofInfested(World worldIn, BlockPos pos, Random rand) {}
    @Shadow(remap = false) public static int blockInfestedCount;

    /**
     * @author Nischhelm
     * @reason stupid, stupid, stupid
     */
    @Overwrite(remap = false)
    public static void canInfestBlock(World worldIn, BlockPos startPos, Random rand, int beckonStage, boolean alwaysTrue) {
        if(beckonStage >= 4){ //stage 4 never actually happens
            srpmixins$infestationReversionLogic(worldIn, startPos, beckonStage);
            return;
        }

        if (blockInfestedCount > SRPConfig.BlockInfestedLimit) return;
        if (worldIn.getDifficulty() == EnumDifficulty.PEACEFUL) return;

        boolean canAffectRock = beckonStage >= 2; //stages 2 and 3, not 1 (or 0)

        //Skip the expensive search for nearby beckons if its result wouldn't matter
        boolean canSpawnBeckon = srpmixins$canSpawnBeckon(worldIn, beckonStage, startPos.up());
        if (!canSpawnBeckon && !srpmixins$hasNeighborToInfest(worldIn, startPos, beckonStage, canAffectRock)) return;

        int convertedCount = 0;
        int maxPivotLvl = 0;

        int range = SRPConfigMobs.venkrolsiiiRange - 1;
        int rangeY = SRPConfigMobs.venkrolsiiiRangeY;
        if(ConfigHandler.fixes.infestation.fixInfestedBlockLimit) {
            switch (beckonStage) {
                case 1:
                    range = SRPConfigMobs.venkrolRange - 1;
                    rangeY = SRPConfigMobs.venkrolRangeY;
                    break;
                case 2:
                    range = SRPConfigMobs.venkrolsiiRange - 1;
                    rangeY = SRPConfigMobs.venkrolsiiRangeY;
                    break;
            }
        }

        AxisAlignedBB axisalignedbb = new AxisAlignedBB(startPos).grow(range+1, rangeY+1, range+1);
        List<EntityPStationaryArchitect> moblist = worldIn.getEntitiesWithinAABB(EntityPStationaryArchitect.class, axisalignedbb);
        if (alwaysTrue) {
            if (moblist.isEmpty()) {
                if (canSpawnBeckon) srpmixins$spawnBeckon(worldIn, startPos);
                return;
            } else {
                boolean anyBeckonInDarkness = false;
                double distSqToNearestBeckon = range * range + 1;

                for (EntityPStationaryArchitect mob : moblist) {
                    if (mob.isPotionActive(SRPPotions.PIVOT_E))
                        maxPivotLvl = Math.max(mob.getActivePotionEffect(SRPPotions.PIVOT_E).getAmplifier() + 1, maxPivotLvl);

                    if (mob.getStageV() >= beckonStage && !anyBeckonInDarkness) {
                        BlockPos venPosUp = mob.getPosition().up();
                        if(ConfigHandler.tweaks.infestation.infestationAreaIsCircular) distSqToNearestBeckon = Math.min(distSqToNearestBeckon, startPos.distanceSq(mob.getPosition()));
                        if (
                            worldIn.getLightBrightness(venPosUp) < (float) SRPConfigSystems.rsBlockLight / 15.0F &&
                            worldIn.getLightFor(EnumSkyBlock.BLOCK, venPosUp) < SRPConfigSystems.rsBlockLight
                        )
                            anyBeckonInDarkness = true;
                    }
                }

                if (!anyBeckonInDarkness || ConfigHandler.tweaks.infestation.infestationAreaIsCircular && distSqToNearestBeckon > range * range) return;
            }
        }

        IBlockState stain = SRPBlocks.InfestedStain.getDefaultState().withProperty(BlockInfestedStain.STAGE, beckonStage);
        IBlockState rubble = SRPBlocks.InfestedRubble.getDefaultState().withProperty(BlockInfestedRubble.STAGE, beckonStage);

        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (EnumFacing facing : EnumFacing.values()) {
            blockPos.setPos(startPos).move(facing);
            IBlockState state = worldIn.getBlockState(blockPos);

            Material material = state.getMaterial();
            if (material == Material.AIR) continue;

            Block block = state.getBlock();
            if (block instanceof IMetaName) continue;

            IBlockState newState = material == Material.ROCK ? rubble : stain;

            boolean generatesAbove = false;
            boolean generatesBelow = false;
            boolean increasesPoints = true;
            IBlockState resultState = null;

            if (block instanceof BlockBase) {
                if (block == SRPBlocks.BiomeHeart || block == SRPBlocks.ColonyHeart) continue;
                if (material != Material.GROUND && material != Material.ROCK) continue;

                if (srpmixins$canUpgrade(block, state, material, beckonStage, canAffectRock))
                    resultState = newState;
                increasesPoints = false;
            } else if(!srpmixins$blockIsBlacklistedForInfestation(worldIn, blockPos, block, state)) {
                if (block.isWood(worldIn, blockPos)) {
                    resultState = SRPBlocks.InfestedTrunk.getDefaultState();
                } else if (material == Material.GROUND || material == Material.GRASS || material == Material.SAND || (material == Material.ROCK && canAffectRock)) {
                    resultState = newState;
                    generatesAbove = true;
                    generatesBelow = true;
                }
            }

            BlockInfestationEvent event = new BlockInfestationEvent(worldIn, startPos, state, resultState, false, beckonStage, generatesAbove, generatesBelow, increasesPoints). setFacing(facing);
            boolean isCanceled = MinecraftForge.EVENT_BUS.post(event);
            if(event.isCanceledFully()) break;
            if(isCanceled) continue;
            if(event.getResultState() == null) continue;
            worldIn.setBlockState(blockPos, event.getResultState());
            if(event.increasesPoints) convertedCount++;
            if(event.generatesAbove) spawnGenFeatureInfested(worldIn, blockPos.up(), rand);
            if(event.generatesBelow) spawnGenRoofInfested(worldIn, blockPos.down(), rand);
        }

        if (convertedCount != 0) {
            blockInfestedCount += convertedCount;
            if (SRPConfigSystems.useEvolution) {
                SRPSaveData data = SRPSaveDataInterface.get(worldIn, null, startPos, EnumSRPSaveDataMethod.ADD_POINTS);

                int dimId = worldIn.provider.getDimension();
                int lock = ConfigHandler.tweaks.phases.points.infestationPenaltyPhase;
                if(lock >= 0 && SRPSaveDataCombined.playerSide(data).getEvolutionPhase(dimId) < lock) return;

                int pointsToAdd = SRPConfigSystems.valueBlock * convertedCount;
                if (maxPivotLvl != 0) pointsToAdd *= SRPConfigSystems.pivotPointMultiplier * maxPivotLvl;

                if(CompatUtil.cotesia.isLoaded()) CotesiaCompat.countInfestationPointsToPlayer(data, dimId, pointsToAdd, true, worldIn, true, true);

                int points = pointsToAdd;
                SRPSaveDataCombined.forEachSide(data, dimId, side ->
                        (lock < 0 || side.getEvolutionPhase(dimId) >= lock)
                        && side.setTotalKills(dimId, points, true, worldIn, true));
            }
        }
    }

    @Unique
    private static void srpmixins$infestationReversionLogic(World worldIn, BlockPos startPos, int beckonStage) {
        BlockPos blockPosAbove = startPos.up();
        Block blockAboveStartPos = worldIn.getBlockState(blockPosAbove).getBlock();

        IBlockState stain = SRPBlocks.InfestedStain.getDefaultState().withProperty(BlockInfestedStain.STAGE, beckonStage);
        IBlockState rubble = SRPBlocks.InfestedRubble.getDefaultState().withProperty(BlockInfestedRubble.STAGE, beckonStage);

        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (EnumFacing facing : EnumFacing.values()) {
            blockPos.setPos(startPos).move(facing);
            IBlockState state = worldIn.getBlockState(blockPos);

            Material material = state.getMaterial();
            if (material == Material.AIR) continue;

            Block block = state.getBlock();
            if (block instanceof IMetaName) continue;

            if (block instanceof BlockBase && (material == Material.GROUND || material == Material.ROCK)) {
                if (block == SRPBlocks.BiomeHeart || block == SRPBlocks.ColonyHeart) continue;

                IBlockState newState = material == Material.ROCK ? rubble : stain;
                //int storedStage = block.getMetaFromState(state);

                //if (type == THISNEVERHAPPENS && storedStage <= 1) {
                worldIn.setBlockState(blockPos, newState);
                worldIn.updateBlockTick(blockPos, newState.getBlock(), 40, 5);
                //}
            }
        }

        Block blockAtStartPos = worldIn.getBlockState(startPos).getBlock();
        if (blockAtStartPos == SRPBlocks.InfestedStain) worldIn.setBlockState(startPos, SRPBlocks.optionalDirt.getDefaultState());
        else if (blockAtStartPos == SRPBlocks.InfestedRubble) worldIn.setBlockState(startPos, SRPBlocks.optionalRub.getDefaultState());

        if (blockAboveStartPos == Blocks.AIR || blockAboveStartPos == SRPBlocks.InfestedBush)
            worldIn.setBlockState(blockPosAbove, SRPBlocks.InfestRemain.getDefaultState());
    }

    @Unique
    private static boolean srpmixins$canUpgrade(Block block, IBlockState state, Material material, int beckonStage, boolean canAffectRock) {
        return beckonStage > block.getMetaFromState(state) && (material != Material.ROCK || canAffectRock);
    }

    @Unique
    private static boolean srpmixins$hasNeighborToInfest(World worldIn, BlockPos startPos, int beckonStage, boolean canAffectRock) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (EnumFacing facing : EnumFacing.values()) {
            IBlockState state = worldIn.getBlockState(blockPos.setPos(startPos).move(facing));
            Material material = state.getMaterial();
            Block block = state.getBlock();

            if (material == Material.AIR || block instanceof IMetaName || block == SRPBlocks.InfestedTrunk) continue;
            if (!(block instanceof BlockBase)) return true;
            if (block == SRPBlocks.BiomeHeart || block == SRPBlocks.ColonyHeart) continue;
            if (material != Material.GROUND && material != Material.ROCK) continue;
            if (srpmixins$canUpgrade(block, state, material, beckonStage, canAffectRock)) return true;
        }
        return false;
    }

    @Unique
    private static boolean srpmixins$canSpawnBeckon(World worldIn, int beckonStage, BlockPos blockPosAbove) {
        if (beckonStage == 1) return false;
        if (worldIn.rand.nextDouble() >= SRPConfigSystems.rsVenkrolEmpty) return false;
        Block blockAbove = worldIn.getBlockState(blockPosAbove).getBlock();
        if (blockAbove != Blocks.AIR && !(blockAbove instanceof BlockBush)) return false;
        return worldIn.getLightBrightness(blockPosAbove) <= 0.46666667F && worldIn.getLightFor(EnumSkyBlock.BLOCK, blockPosAbove) <= 7;
    }

    @Unique
    private static void srpmixins$spawnBeckon(World worldIn, BlockPos startPos) {
        EntityVenkrol newBeckon = new EntityVenkrol(worldIn);
        newBeckon.setLocationAndAngles(startPos.getX(), startPos.getY() + 1, startPos.getZ(), 0.0F, 0.0F);
        worldIn.spawnEntity(newBeckon);
        newBeckon.cannotDespawn(!ConfigHandler.tweaks.infestation.stopRemainBeckonDespawn);
        if(CompatUtil.cotesia.isLoaded()) CotesiaCompat.handleSpawnedBeckon(worldIn, true, newBeckon);
    }

    @Unique private static final Map<Block, Boolean> srpmixins$isBlockListed = new HashMap<>();

    @Unique
    private static boolean srpmixins$blockIsBlacklistedForInfestation(World worldIn, BlockPos pos, Block block, IBlockState state) {
        float hardness = state.getBlockHardness(worldIn, pos);
        if(hardness < 0.0F || hardness > SRPConfigSystems.rsBlockIMaxH) return true;

        if (!state.isFullCube() || block.isPassable(worldIn, pos) ||
                block instanceof BlockBreakable ||
                block instanceof BlockContainer ||
                block instanceof BlockHorizontal ||
                block instanceof BlockTNT ||
                block instanceof IPlantable ||
                block instanceof BlockMobSpawner) return true;
        else {
            Boolean cached = srpmixins$isBlockListed.get(block);
            if(cached != null) return cached != SRPConfigSystems.blockBListWhite;
            ResourceLocation loc = block.getRegistryName();
            if(loc == null) return SRPConfigSystems.blockBListWhite;
            String blockName = loc.toString();
            boolean isInList = Arrays.stream(SRPConfigSystems.blockBList).anyMatch(blockName::contains);
            srpmixins$isBlockListed.put(block, isInList);

            return isInList != SRPConfigSystems.blockBListWhite;
        }
    }
}