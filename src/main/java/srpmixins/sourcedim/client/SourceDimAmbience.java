package srpmixins.sourcedim.client;

import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.sourcedim.SRPWorldProvider;

import java.util.Random;

/**
 * Ambient sounds for the source dimension: sometimes a parasite sound plays somewhere around the player,
 * a bit deeper than normal, as if something is moving in the dark nearby.
 */
@Mod.EventBusSubscriber(value = Side.CLIENT)
public class SourceDimAmbience {

    /** Sounds play this far away from the player (horizontally), in blocks. */
    private static final double MIN_DISTANCE = 8.0D;
    private static final double MAX_DISTANCE = 22.0D;

    /** Pitch range, below 1 is deeper. */
    private static final float MIN_PITCH = 0.55F;
    private static final float MAX_PITCH = 0.85F;

    private static final Random RAND = new Random();
    private static SoundEvent[] sounds = null;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !SRPMixinsConfigHandler.tweaks.sourcedim.isEnabled) return;
        Minecraft mc = Minecraft.getMinecraft();
        WorldClient world = mc.world;
        EntityPlayerSP player = mc.player;
        if (world == null || player == null || mc.isGamePaused()) return;
        if (!SRPWorldProvider.isSourceDimension(world)) return;
        if (!SRPMixinsConfigHandler.tweaks.sourcedim.atmosphere.ambientSounds) return;
        if (RAND.nextInt(Math.max(1, SRPMixinsConfigHandler.tweaks.sourcedim.atmosphere.ambientSoundInterval)) != 0) return;

        if (sounds == null) sounds = new SoundEvent[]{
                SRPSounds.HOST_GROWL, SRPSounds.CARRIER_GROWL,
                SRPSounds.SHYCO_GROWL, SRPSounds.NOGLA_GROWL, SRPSounds.HULL_GROWL, SRPSounds.LUM_GROWL,
                SRPSounds.ARANRAC_STEP, SRPSounds.SMALL_STEPS, SRPSounds.MONSTER_STEP,
                SRPSounds.FLESH_GROWL, SRPSounds.FLESH_GROW, SRPSounds.FLESH_EAT, SRPSounds.TENDRIL,
                SRPSounds.MUDO_GROWL, SRPSounds.LODO_GROWL, SRPSounds.GANRO_GROWL, SRPSounds.ESOR_GROWL
        };

        SoundEvent sound = sounds[RAND.nextInt(sounds.length)];
        if (sound == null) return;

        double angle = RAND.nextDouble() * Math.PI * 2.0D;
        double distance = MIN_DISTANCE + RAND.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
        double x = player.posX + Math.cos(angle) * distance;
        double z = player.posZ + Math.sin(angle) * distance;
        double y = player.posY + RAND.nextDouble() * 8.0D - 4.0D;
        float pitch = MIN_PITCH + RAND.nextFloat() * (MAX_PITCH - MIN_PITCH);

        //Volume above 1 makes sounds audible from further away (16 blocks per 1 volume), they don't get louder up close
        world.playSound(x, y, z, sound, SoundCategory.AMBIENT, (float) SRPMixinsConfigHandler.tweaks.sourcedim.atmosphere.ambientSoundVolume, pitch, false);
    }
}
