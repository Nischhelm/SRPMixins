package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.ancient.EntityTerla;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityPheon;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import fermiumbooter.annotations.MixinConfig;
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
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.DamageFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityProjectileHomming.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = DamageFixes.DIR, defaultEnabled = true,
        name = DamageFixes.FIX_MELEE_AURA_AND_HOMING_MISSILE_DAMAGE
)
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
        if (this.owner instanceof EntityTerla) baseDamage = ConfigHandler.fixes.damage.overlordProjectileDamage * SRPConfig.globalDamageMultiplier;
        else if (this.owner instanceof EntityPheon) baseDamage = ConfigHandler.fixes.damage.haunterProjectileDamage * SRPConfig.globalDamageMultiplier;
        else return;

        //Applies the owners attack damage modifiers (Stat Increase Rules) to the configured damage
        IAttributeInstance atkAttr = this.owner.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        double ownerBaseValue = atkAttr.getBaseValue();
        atkAttr.setBaseValue(baseDamage);
        this.damage = (float) atkAttr.getAttributeValue();
        atkAttr.setBaseValue(ownerBaseValue);
    }
}
