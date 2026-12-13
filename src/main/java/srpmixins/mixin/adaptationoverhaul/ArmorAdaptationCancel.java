package srpmixins.mixin.adaptationoverhaul;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.AdaptationTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = AdaptationTweaks.DIR, defaultEnabled = true,
        name = AdaptationTweaks.OVERHAUL_ADAPTATION
)
public class ArmorAdaptationCancel {
    //SRP 1.10+ moved the armor loop from entityHurt into playerArmor
    @ModifyExpressionValue(
            method = {"entityHurt", "playerArmor"},
            at = @At(value = "INVOKE", target = "Ljava/util/Iterator;hasNext()Z"),
            remap = false
    )
    private boolean srpmixins_cancelOldHandling(boolean original){
        return false;
    }
}
