package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// fixed in SRP 1.10.x
@Mixin(EntityParasiteBase.class)
public abstract class ColonyBonusFullHeal {
    @ModifyArg(
            method = "setColonyBonus",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;setHealth(F)V", remap = true),
            remap = false
    )
    private float srpmixins_healToFullMaxHealth(float health) {
        return ((EntityLivingBase) (Object) this).getMaxHealth();
    }
}
