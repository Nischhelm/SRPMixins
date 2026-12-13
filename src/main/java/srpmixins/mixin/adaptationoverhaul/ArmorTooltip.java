package srpmixins.mixin.adaptationoverhaul;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.math.RoundingMode;

@Mixin(WeaponToolArmorBase.class)
public class ArmorTooltip {
    @ModifyExpressionValue(
            method = "addInformation",
            at = @At(value = "FIELD", target = "Ljava/math/RoundingMode;DOWN:Ljava/math/RoundingMode;")
    )
    private RoundingMode srpmixins_roundCorrectly(RoundingMode original){
        return RoundingMode.HALF_UP;
    }
}
