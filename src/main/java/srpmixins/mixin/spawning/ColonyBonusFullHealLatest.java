package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

/** {@link ColonyBonusFullHeal} for SRP 1.10+, which applies the colony bonus in SRPEventHandlerBus */
// fixed in SRP 1.10.11
@SRPVersions(since = "1.10.0", until = "1.10.11")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_COLONY_BONUS_HEALTH_NOT_FULL
)
public abstract class ColonyBonusFullHealLatest {
    @ModifyArg(
            method = "applyColony",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;setHealth(F)V", remap = true),
            remap = false
    )
    private float srpmixins_healToFullMaxHealth(float health, @Local(argsOnly = true) EntityParasiteBase parasite) {
        return parasite.getMaxHealth();
    }
}
