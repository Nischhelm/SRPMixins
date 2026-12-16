package srpmixins.mixin.potions.clientpotioncancel;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.PrintStream;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.PotionFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPPotions.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PotionFixes.DIR, defaultEnabled = true,
        name = PotionFixes.FIX_CLIENTSIDE_POTIONS
)
public class SRPPotionsMixin {
    @Inject(
            method = "applyStackPotion",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_cancelClientPotion(Potion effect, EntityLivingBase entity, int duration, int amp, CallbackInfo ci){
        if(entity.world.isRemote)
            ci.cancel();
    }

    @WrapWithCondition(
            method = "applySense",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V")
    )
    private static boolean srpmixins_cancelClientPotion(EntityLivingBase instance, PotionEffect potionEffect){
        return !instance.world.isRemote;
    }

    @Redirect(
            method = "applyStackPotion",
            at = @At(value = "INVOKE", target = "Ljava/io/PrintStream;println(Ljava/lang/String;)V"),
            remap = false
    )
    private static void srpmixins_cancelDebugMsg(PrintStream instance, String x){
        //no op, dont send debug msg
    }
}
