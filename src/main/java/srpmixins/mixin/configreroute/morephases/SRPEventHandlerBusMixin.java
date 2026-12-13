package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPEventHandlerBusMixin {
    @WrapMethod(method = "getSleepPointP", remap = false)
    private int srpmixins_getSleepPointP(byte phase, Operation<Integer> original){
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 0;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).sleepPenalty;
    }

    @WrapMethod(method = "setCOTH", remap = false)
    private void srpmixins_setCOTH(EntityLivingBase target, byte phase, Operation<Void> original) {
        if(phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            if (!target.isChild() && target.getRNG().nextFloat() < ConfigHandler.tweaks.phases.morePhases.get(phase).cothSpawnChance)
                target.addPotionEffect(new PotionEffect(SRPPotions.COTH_E, 3600, 0, false, false));
    }

    @ModifyExpressionValue(
            method = "cropGrow",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getEvolutionPhase(I)B"),
            remap = false
    )
    private byte srpmixins_cropGrow(byte phase, @Local(argsOnly = true) BlockEvent.CropGrowEvent.Pre event, @Cancellable CallbackInfo ci){
        if(phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            if (event.getWorld().rand.nextFloat() < ConfigHandler.tweaks.phases.morePhases.get(phase).cropGrowStunned)
                event.setResult(Event.Result.DENY);
        ci.cancel();
        return phase;
    }
}
