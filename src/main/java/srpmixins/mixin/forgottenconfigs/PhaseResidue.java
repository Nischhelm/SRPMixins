package srpmixins.mixin.forgottenconfigs;

import com.dhanantry.scapeandrunparasites.block.BlockInfestedRemain;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(BlockInfestedRemain.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.USE_FORGOTTEN_CONFIGS
)
public abstract class PhaseResidue {
    @ModifyReturnValue(
            method = "getEvoResidue",
            at = @At("RETURN"),
            remap = false
    )
    private int srpmixins_useAllPhaseResidueConfigs(int original, @Local(argsOnly = true) byte phase) {
        switch (phase) {
            case 9:  return SRPConfigSystems.phaseResidueNine;
            case 10: return SRPConfigSystems.phaseResidueTen;
        }
        return original;
    }
}
