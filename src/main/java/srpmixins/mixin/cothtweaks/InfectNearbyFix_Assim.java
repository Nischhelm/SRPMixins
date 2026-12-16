package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityPInfected.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.FIX_INFECT_NEARBY_VISIBILITY
)
public abstract class InfectNearbyFix_Assim {
    @WrapWithCondition(
            method = "InfectNearby",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V", remap = true),
            remap = false
    )
    private boolean srpmixins_checkForVisibility(EntityLivingBase instance, PotionEffect potionEffect, @Local(name = "entity") EntityLivingBase entity, @Local(name = "mob") EntityLivingBase mob){
        return entity.canEntityBeSeen(mob);
    }
}
