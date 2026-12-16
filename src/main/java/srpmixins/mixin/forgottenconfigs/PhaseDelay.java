package srpmixins.mixin.forgottenconfigs;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.USE_FORGOTTEN_CONFIGS
)
public abstract class PhaseDelay {
    @Inject(
            method = "getDelay",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private void srpmixins_useAllPhaseDelayConfigs(byte phase, CallbackInfoReturnable<Integer> cir) {
        switch (phase) {
            case 9: cir.setReturnValue(SRPConfigSystems.phaseDelayTicksNine); break;
            case 10: cir.setReturnValue(SRPConfigSystems.phaseDelayTicksTen); break;
        }
    }
}
