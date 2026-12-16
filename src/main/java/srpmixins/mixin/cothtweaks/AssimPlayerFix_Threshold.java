package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfPlayer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityInfPlayer.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.FIX_SIM_ADVENTURER_POINTS
)
public abstract class AssimPlayerFix_Threshold {
    @ModifyReturnValue(
            method = "canSpawnByIDData",
            at = @At(value = "RETURN"),
            remap = false
    )
    private int srpmixins_fixSimSpiderMinAssimilations(int original) {
        return ConfigHandler.fixes.coth.assimPlayerMinAssimilations;
    }
}