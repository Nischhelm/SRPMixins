package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.ancient.EntityTerla;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityPheon;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.config.SRPMixinsConfigHandler;

// fixed in SRP 1.10.x
@Mixin(EntityProjectileHomming.class)
public abstract class OverlordHaunterRangedFix {
    @Shadow(remap = false) private EntityLivingBase owner;
    @Shadow(remap = false) private float damage;

    @Inject(
            method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/Entity;F)V",
            at = @At(value = "TAIL"),
            remap = false
    )
    private void srpmixins_fixRangedDmg(World worldIn, EntityLivingBase ownerIn, Entity targetIn, float damage, CallbackInfo ci){
        float baseDamage;
        if (this.owner instanceof EntityTerla) baseDamage = SRPMixinsConfigHandler.fixes.damage.overlordProjectileDamage * SRPConfig.globalDamageMultiplier;
        else if (this.owner instanceof EntityPheon) baseDamage = SRPMixinsConfigHandler.fixes.damage.haunterProjectileDamage * SRPConfig.globalDamageMultiplier;
        else return;

        //Applies the owners attack damage modifiers (Stat Increase Rules) to the configured damage
        IAttributeInstance atkAttr = this.owner.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        double ownerBaseValue = atkAttr.getBaseValue();
        atkAttr.setBaseValue(baseDamage);
        this.damage = (float) atkAttr.getAttributeValue();
        atkAttr.setBaseValue(ownerBaseValue);
    }
}
