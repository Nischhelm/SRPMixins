package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityDorpa;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.CothTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityDorpa.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothTweaks.DIR, defaultEnabled = true,
        name = CothTweaks.SIM_BIG_SPIDER_MIN_ASSIMILATIONS,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class AssimBigSpiderSpawnFix {
    @ModifyReturnValue(
            method = "canSpawnByIDData",
            at = @At(value = "RETURN"),
            remap = false
    )
    private int srpmixins_fixSimSpiderMinAssimilations(int original) {
        return ConfigHandler.tweaks.coth.assimBigSpiderMinAssimilations;
    }
}