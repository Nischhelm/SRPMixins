package srpmixins.mixin.paradmgfix.statmultis;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileDragonE;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileWebball;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.DamageFixes;

@Mixin(value = {
        EntityProjectileAlafhaBall.class,
        EntityProjectileWebball.class,
        EntityProjectileDragonE.class
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = DamageFixes.DIR, defaultEnabled = true,
        name = DamageFixes.PROJECTILES_USE_ATTACK_ATTRIBUTE
)
public abstract class EntityLivingBaseProjFix extends EntityFireball {
    public EntityLivingBaseProjFix(World worldIn) {
        super(worldIn);
    }

    @ModifyArg(
            method = "onImpact",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z")
    )
    private float srpmixins_fixProjDmg(float original, @Local EntityLivingBase target) {
        if(this.shootingEntity != null){
            //Automatically has stat increase rules
            return (float) this.shootingEntity.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        } else
            return original;
    }
}
