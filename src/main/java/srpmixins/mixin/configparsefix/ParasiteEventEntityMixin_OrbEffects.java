package srpmixins.mixin.configparsefix;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.configparse.ParaOrbEffect;

import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.FIX_CONFIG_LIST_PARSING
)
public abstract class ParasiteEventEntityMixin_OrbEffects {
    @Inject(
            method = "orbApplyEffects",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_orbApplyEffects(EntityLivingBase target, EntityParasiteBase orbCreator, String[] unused, int mobCount, CallbackInfo ci) {
        List<ParaOrbEffect> orbEffects = SRPConfigProvider.orbEffects.get(orbCreator.getParasiteIDRegister());
        if (orbEffects == null) return; //other mobs not from base SRP -> fallback to default less performant behavior

        boolean targetIsPara = target instanceof EntityParasiteBase;

        for (ParaOrbEffect orbEffect : orbEffects) {
            int duration = orbEffect.effect.getDuration();
            int amp = orbEffect.effect.getAmplifier();
            Potion potion = orbEffect.effect.getPotion();

            if (orbEffect.mobDivisorAmplifier != 0) amp += mobCount / orbEffect.mobDivisorAmplifier;
            if (orbEffect.mobDivisorDuration != 0) duration += mobCount / orbEffect.mobDivisorDuration * 20;

            switch (orbEffect.applicationMode) {
                case ParaOrbEffect.SELF:
                    orbCreator.addPotionEffect(new PotionEffect(potion, duration, amp, false, false));
                    break;
                case ParaOrbEffect.PARAS:
                    if (targetIsPara) SRPPotions.applyStackPotion(potion, target, duration, amp);
                    break;
                case ParaOrbEffect.OTHER:
                default:
                    if (!targetIsPara) SRPPotions.applyStackPotion(potion, target, duration, amp);
                    break;
            }
        }

        ci.cancel();
    }
}
