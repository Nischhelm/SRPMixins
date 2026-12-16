package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.potion.SRPEffectBase;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPEffectBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.FIX_SRPCOTHIMMUNITY_TAG
)
public abstract class SRPEffectBaseMixin {
    @Inject(
            method = "effectCOTH",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private void srpmixins_secureImmunity(EntityLivingBase entity, int amplifier, CallbackInfo ci){
        NBTTagCompound tags = entity.getEntityData();
        if (tags.hasKey("srpcothimmunity") && tags.getInteger("srpcothimmunity") == 0){
            entity.removeActivePotionEffect(SRPPotions.COTH_E);
            ci.cancel();
        }
    }
}