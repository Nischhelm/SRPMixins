package srpmixins.mixin.features;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.ItemTweaks;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as each class only exists in one SRP version, which also means the target method isn't remapped, so both names are listed.
//SRP 1.10+ shares ItemCompass$1 between the node, colony and origin compass
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.item.ItemNodeColonyCompass$1",
        "com.dhanantry.scapeandrunparasites.item.ItemCompass$1"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ItemTweaks.DIR, defaultEnabled = true,
        name = ItemTweaks.NODE_COMPASS_MAX_DISTANCE,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class NodeCompassFix_Property {
    @ModifyExpressionValue(
            method = {"apply", "func_185085_a"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldProvider;isSurfaceWorld()Z", remap = true),
            remap = false
    )
    private boolean srpmixins_skipUselessCheck(boolean original){
        return true; //no need to copy this behavior from normal compass
    }

    @WrapOperation(
            method = {"apply", "func_185085_a"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;positiveModulo(FF)F", remap = true),
            remap = false
    )
    private float srpmixins_fixAngle(float numerator, float denominator, Operation<Float> original){
        //turn 17 degrees (1.5 registered icons) so the needle actually points at the target
        return original.call(numerator, denominator)+0.047F;
    }
}
