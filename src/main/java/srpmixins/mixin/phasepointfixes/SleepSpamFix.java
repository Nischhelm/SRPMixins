package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.PhasePointsConfig;

//SRP 1.10.0 to 1.10.4 call another setTotalKills overload, which none of the handlers here target
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = true,
        name = PhasePointsConfig.FIX_SLEEP_SPAM_PENALTY
)
public abstract class SleepSpamFix {
    //Skipping the night wakes players via WorldServer.wakeAllPlayers without updateWorld, manually leaving the bed sets it
    @WrapWithCondition(
            method = "playerUp",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z"),
            remap = false
    )
    private boolean srpmixins_sleepSpamFix(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, @Local(argsOnly = true) PlayerWakeUpEvent event){
        return !event.updateWorld();
    }

    @WrapWithCondition(
            method = "playerUp",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZZI)Z"),
            remap = false
    )
    private boolean srpmixins_sleepSpamFixLatest(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, boolean isFromSleep, int srcID, @Local(argsOnly = true) PlayerWakeUpEvent event){
        return srpmixins_sleepSpamFix(data, id, in, plus, world, canChangePhase, event);
    }
}
