package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.config.ConfigHandler;

@Mixin(EntityPStationary.class)
public abstract class EntityPStationaryMixin {
    @WrapMethod(method = "getRSChance", remap = false)
    public double srpmixins_getRSChance(byte phase, Operation<Double> original) {
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 0.0;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).reinforcementChance;
    }
}
