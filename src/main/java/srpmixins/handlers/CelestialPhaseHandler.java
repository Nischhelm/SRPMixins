package srpmixins.handlers;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import srpmixins.util.customphasemechanics.CelestialPhases;

//SRP 1.10+ only: resends the celestial night when the phase of a player changed
public class CelestialPhaseHandler {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof EntityPlayerMP)) return;
        if (event.player.ticksExisted % 20 != 0) return;
        CelestialPhases.syncIfPhaseChanged((EntityPlayerMP) event.player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CelestialPhases.forget(event.player);
    }
}
