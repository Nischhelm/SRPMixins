package srpmixins.mixin.potions;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.PotionTweaks;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as PotionFoster only exists in SRP 1.10+, which also means performEffect isn't remapped, so both names are listed
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.potion.SRPEffectBase",
        "com.dhanantry.scapeandrunparasites.potion.PotionFoster"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PotionTweaks.DIR, defaultEnabled = true,
        name = PotionTweaks.FOSTER_CHANCE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class FosterNerf {
    @WrapWithCondition(
            method = {"effectFoster", "performEffect", "func_76394_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityPMalleable;increaseAllResistances()V"),
            remap = false
    )
    private boolean srpmixins_nerfFoster(EntityPMalleable instance){
        return instance.getRNG().nextFloat() < ConfigHandler.tweaks.potions.fosterChance;
    }
}
