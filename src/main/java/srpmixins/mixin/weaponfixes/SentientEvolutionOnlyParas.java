package srpmixins.mixin.weaponfixes;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.WeaponTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(WeaponToolMeleeBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = WeaponTweaks.DIR, defaultEnabled = false,
        name = WeaponTweaks.EVOLUTION_ONLY_FROM_PARASITES
)
public abstract class SentientEvolutionOnlyParas {

    @Inject(
            method = "hitEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getTagCompound()Lnet/minecraft/nbt/NBTTagCompound;"),
            cancellable = true
    )
    private void srpmixins_disableIfNotPara(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker, CallbackInfoReturnable<Boolean> cir, @Local(name = "flag") boolean flag) {
        if(!(target instanceof EntityParasiteBase)) cir.setReturnValue(flag);
    }
}