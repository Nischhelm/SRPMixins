package srpmixins.mixin.potions;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.potion.SRPEffectBase;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.PotionTweaks;

@Mixin(SRPEffectBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PotionTweaks.DIR, defaultEnabled = true,
        name = PotionTweaks.FOSTER_CHANCE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class FosterNerf {
    @WrapWithCondition(
            method = "effectFoster",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityPMalleable;increaseAllResistances()V"),
            remap = false
    )
    private boolean srpmixins_nerfFoster(EntityPMalleable instance){
        return ConfigHandler.tweaks.potions.fosterChance < 0 || instance.getRNG().nextFloat() < ConfigHandler.tweaks.potions.fosterChance;
    }
}
