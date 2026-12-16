package srpmixins.mixin.potions;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.PotionTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PotionTweaks.DIR, defaultEnabled = false,
        name = PotionTweaks.FEAR_DAMAGE_ONLY_WHEN_FLYING
)
public abstract class FearDmgCondition {
    @ModifyExpressionValue(
            method = "mobFear",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;onGround:Z")
    )
    private boolean srpmixins_modifyFearCondition(boolean original){
        return true; //is on ground -> no dmg multi if jumping/falling
    }
}
