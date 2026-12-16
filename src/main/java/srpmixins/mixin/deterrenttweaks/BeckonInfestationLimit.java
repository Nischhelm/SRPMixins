package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.InfestationFixes;
import srpmixins.config.folders.tweaks.InfestationTweaks;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationTweaks.DIR, defaultEnabled = false,
        name = InfestationTweaks.INFESTATION_PERFORMANCE_OVERHAUL,
        condition = MixinConfig.Condition.FALSE
)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationFixes.DIR, defaultEnabled = true,
        name = InfestationFixes.FIX_BLOCK_INFESTATION_LIMIT
)
public abstract class BeckonInfestationLimit {
    @ModifyExpressionValue(
            method = "canInfestBlock",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigMobs;venkrolsiiiRange:I"),
            remap = false
    )
    private static int srpmixins_limitInfestation(int original, @Local(argsOnly = true) int stage) {
        switch (stage) {
            case 1: return SRPConfigMobs.venkrolRange;
            case 2: return SRPConfigMobs.venkrolsiiRange;
            case 3: return SRPConfigMobs.venkrolsiiiRange;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "canInfestBlock",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigMobs;venkrolsiiiRangeY:I"),
            remap = false
    )
    private static int srpmixins_limitInfestationY(int original, @Local(argsOnly = true) int stage) {
        switch (stage) {
            case 1: return SRPConfigMobs.venkrolRangeY;
            case 2: return SRPConfigMobs.venkrolsiiRangeY;
            case 3: return SRPConfigMobs.venkrolsiiiRangeY;
        }
        return original;
    }
}