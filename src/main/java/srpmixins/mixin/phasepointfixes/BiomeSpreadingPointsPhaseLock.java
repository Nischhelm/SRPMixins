package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.PhasePointsConfig;
import srpmixins.util.OperationUtil;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;

//@Pseudo as BlockParasiteSpreading only exists in SRP 1.10+
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld",
        "com.dhanantry.scapeandrunparasites.block.BlockParasiteSpreading"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = true,
        name = PhasePointsConfig.BIOME_SPREADING_PENALTY_FIRST_PHASE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class BiomeSpreadingPointsPhaseLock {
    @WrapOperation(
            method = {"spreadBiomeBlockStain", "spreadBiomeBlockTrunk"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z"),
            remap = false
    )
    private static boolean srpmixins_phaseLockBlock(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, Operation<Boolean> original) {
        int startPhase = ConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase;
        return SRPSaveDataCombined.forEachSide(data, id, side ->
                side.getEvolutionPhase(world.provider.getDimension()) >= startPhase
                && original.call(side, id, in, plus, world, canChangePhase));
    }

    @WrapOperation(
            method = {"spreadBiomeBlockStain", "spreadBiomeBlockTrunk"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZI)Z"),
            remap = false
    )
    private static boolean srpmixins_phaseLockBlockLatest(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, int srcId, Operation<Boolean> original) {
        return srpmixins_phaseLockBlock(data, id, in, plus, world, canChangePhase, OperationUtil.appendArgs(original, srcId));
    }
}
