package srpmixins.mixin.configreroute.morephases.latest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.Tags;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.config.providers.MorePhasesConfigProvider;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.11")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.dislodgement.DislodgementConfig")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class DislodgementConfigMixin {
    //Max phase that gets a list of allowed dislodgements. SRP counts with a byte, which would overflow after 127
    @ModifyConstant(method = "reloadTriggersAndPhases", constant = @Constant(intValue = 10), remap = false)
    private static int srpmixins_modifyMaxPhase(int constant){
        return Math.min(SRPConfigProvider.getMaxPhase(), Byte.MAX_VALUE - 1);
    }

    @WrapMethod(method = "getPhaseList", remap = false)
    private static String[] srpmixins_getPhaseList(byte phase, Operation<String[]> original){
        return MorePhasesConfigProvider.getLatestDislodgements(phase, original::call);
    }

    @WrapMethod(method = "getPhaseCooldownMultiplier", remap = false)
    private static double srpmixins_getCooldownMultiplier(byte phase, Operation<Double> original){
        return MorePhasesConfigProvider.getLatestValue(phase, s -> s.disloCooldownMultiplier, p -> original.call((byte) p));
    }

    @WrapMethod(method = "getPhaseDurationMultiplier", remap = false)
    private static double srpmixins_getDurationMultiplier(byte phase, Operation<Double> original){
        return MorePhasesConfigProvider.getLatestValue(phase, s -> s.disloDurationMultiplier, p -> original.call((byte) p));
    }

    @WrapMethod(method = "getPhaseCostMultiplier", remap = false)
    private static double srpmixins_getCostMultiplier(byte phase, Operation<Double> original){
        return MorePhasesConfigProvider.getLatestValue(phase, s -> s.disloCostMultiplier, p -> original.call((byte) p));
    }

    @WrapMethod(method = "getPhaseValueMultiplier", remap = false)
    private static double srpmixins_getValueMultiplier(byte phase, Operation<Double> original){
        return MorePhasesConfigProvider.getLatestValue(phase, s -> s.disloValueMultiplier, p -> original.call((byte) p));
    }
}
