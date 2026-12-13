package srpmixins.mixin.adaptationoverhaul;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.AdaptationTweaks;
import srpmixins.util.SupportsLatestSRP;

import java.math.RoundingMode;

@SupportsLatestSRP
@Mixin(WeaponToolArmorBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = AdaptationTweaks.DIR, defaultEnabled = true,
        name = AdaptationTweaks.OVERHAUL_ADAPTATION
)
public class ArmorTooltip {
    @ModifyExpressionValue(
            method = "addInformation",
            at = @At(value = "FIELD", target = "Ljava/math/RoundingMode;DOWN:Ljava/math/RoundingMode;")
    )
    private RoundingMode srpmixins_roundCorrectly(RoundingMode original){
        return RoundingMode.HALF_UP;
    }
}
