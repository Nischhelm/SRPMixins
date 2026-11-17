package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SRPEventHandlerBus.class)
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
}
