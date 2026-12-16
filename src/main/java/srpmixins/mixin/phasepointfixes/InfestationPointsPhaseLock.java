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
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;

//@Pseudo as BeckonBlockInfestation only exists in SRP 1.10+
@Pseudo
//SRP 1.10.0 to 1.10.4 call another setTotalKills overload, which none of the handlers here target
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld",
        "com.dhanantry.scapeandrunparasites.util.convert.BeckonBlockInfestation"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = true,
        name = PhasePointsConfig.INFESTATION_PENALTY_FIRST_PHASE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class InfestationPointsPhaseLock {
    @WrapOperation(
            method = "canInfestBlock",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z"),
            remap = false
    )
    private static boolean srpmixins_phaseLockBlock(SRPSaveData data, int dimId, int points, boolean plus, World world, boolean canChangePhase, Operation<Boolean> original) {
        int startPhase = ConfigHandler.tweaks.phases.points.infestationPenaltyPhase;
        return SRPSaveDataCombined.forEachSide(data, dimId, side ->
                side.getEvolutionPhase(dimId) >= startPhase
                && original.call(side, dimId, points, plus, world, canChangePhase));
    }

    @WrapOperation(
            method = "beckonInfestation",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZI)Z"),
            remap = false
    )
    private static boolean srpmixins_phaseLockBlockLatest(SRPSaveData data, int dimId, int points, boolean plus, World world, boolean canChangePhase, int srcId, Operation<Boolean> original) {
        return srpmixins_phaseLockBlock(data, dimId, points, plus, world, canChangePhase, OperationUtil.appendArgs(original, srcId));
    }
}
