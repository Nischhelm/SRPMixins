package srpmixins.mixin.phasepointfixes.lures;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.LureFixes;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = LureFixes.DIR, defaultEnabled = true,
        name = LureFixes.FIX_CARCASSES_NOT_WORKING_DURING_COOLDOWN
)
public abstract class CarcassCooldownBypass {
    @ModifyExpressionValue(
            method = "setTotalKills",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getCooldown(Lnet/minecraft/world/World;I)I"),
            remap = false
    )
    private int srpmixins_cancelIfMinus(int original, @Local(argsOnly = true, ordinal = 1) int points, @Local(argsOnly = true, ordinal = 0) boolean isAdding) {
        //Chunk Phases handles it internally in CapabilityEvoPoints
        if(CustomPhaseModes.chunkPhasesOnly()) return original;

        //No cooldown point change block if reducing points
        if (original != 0 && points < 0 && isAdding) return 0;

        //Default behavior
        return original;
    }
}