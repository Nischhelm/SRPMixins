package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.AdaptationFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.2")
@Mixin(EntityPMalleable.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = AdaptationFixes.DIR, defaultEnabled = true,
        name = AdaptationFixes.FIX_ADAPTATION_BONUS_CONFIG
)
public abstract class AdaptationBonusFix {
    @ModifyReceiver(
            method = "getChanceLearn",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;split(Ljava/lang/String;)[Ljava/lang/String;"),
            remap = false
    )
    private String srpmixins_useCorrectList(String instance, String regex, @Local int i){
        return SRPConfig.adaptationDimStrong[i];
    }
}
