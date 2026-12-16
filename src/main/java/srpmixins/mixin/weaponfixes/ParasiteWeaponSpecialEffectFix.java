package srpmixins.mixin.weaponfixes;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.WeaponFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityParasiteBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = WeaponFixes.DIR, defaultEnabled = true,
        name = WeaponFixes.FIX_PARASITE_WEAPON_DAMAGE
)
public abstract class ParasiteWeaponSpecialEffectFix extends EntityMob {

    public ParasiteWeaponSpecialEffectFix(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = "attackEntityFrom",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityMob;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z")
    )
    private boolean srpmixins_fixParasiteWeaponDmg(boolean original, @Cancellable CallbackInfoReturnable<Boolean> cir) {
        //Return after all super.attackEntityFrom's
        cir.setReturnValue(original);
        return original;
    }
}