package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.FIX_MIN_ASSIMILATIONS_ZERO
)
public abstract class MinAssimilationsFix {
    @ModifyReturnValue(
            method = "getNumberIDDataSpawn",
            at = @At(value = "RETURN"),
            remap = false
    )
    private int srpmixins_fixMinAssimilations(int original) {
        //return 0 if not found, so setting min assimilation configs to 0 will actually work
        if(original == -1) return 0;
        return original;
    }
}