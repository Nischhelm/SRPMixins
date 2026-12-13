package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class ParasiteEventEntityMixin {
    @WrapMethod(method = "getScentBonus", remap = false)
    private static int srpmixins_getScentBonus(byte phase, Operation<Integer> original) {
        if(!SRPConfigSystems.useEvolution || phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 1;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).scentDeathBonus;
    }

    @WrapMethod(method = "getScentReactionBonus", remap = false)
    private static byte srpmixins_getScentReactionBonus(byte phase, Operation<Integer> original) {
        if(!SRPConfigSystems.useEvolution) return SRPConfigSystems.scentGoActive;
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 127;
        return (byte) ConfigHandler.tweaks.phases.morePhases.get(phase).scentReactionBonus;
    }

    @ModifyExpressionValue(
            method = "getRSchance",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getEvolutionPhase(I)B"),
            remap = false
    )
    private static byte srpmixins_getRSchance(byte phase, @Cancellable CallbackInfoReturnable<Double> cir) {
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            cir.setReturnValue(0.0);
        else
            cir.setReturnValue(ConfigHandler.tweaks.phases.morePhases.get(phase).reinforcementChance);

        return -69; //don't run original code
    }

    @ModifyExpressionValue(
            method = "spawnBeckonE",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getEvolutionPhase(I)B"),
            remap = false
    )
    private static byte srpmixins_spawnBeckonE(byte phase, @Local(argsOnly = true) SRPWorldData data, @Local(argsOnly = true) World world, @Local(argsOnly = true) EntityParasiteBase parasite) {
        if(phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            ParasiteEventEntity.spawnBeckonNE(data, ConfigHandler.tweaks.phases.morePhases.get(phase).reinforcementChance, world, parasite);
        return -69; //don't run original code
    }
}
