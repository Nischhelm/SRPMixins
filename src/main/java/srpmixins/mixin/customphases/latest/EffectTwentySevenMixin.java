package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CelestialPhases;

import java.util.Collections;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.1")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.celestial.effects.EffectTwentySeven")
public abstract class EffectTwentySevenMixin {
    //Only enrage the parasites where Twenty-Seven is in the sky
    @WrapOperation(
            method = "onNightStart",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V", remap = true),
            remap = false
    )
    private void srpmixins_onlyWhereActive(EntityParasiteBase parasite, PotionEffect effect, Operation<Void> original) {
        if (!CelestialPhases.filter(parasite.world, Collections.singleton(CelestialPhases.TWENTY_SEVEN), null, parasite.getPosition()).isEmpty())
            original.call(parasite, effect);
    }
}
