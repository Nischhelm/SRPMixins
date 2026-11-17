package srpmixins.compat;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.PlayerDisconnectedEvent;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import de.maxhenkel.voicechat.plugins.impl.opus.JavaOpusDecoderImpl;
import de.maxhenkel.voicechat.voice.common.AudioUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.registry.ModPotions;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ForgeVoicechatPlugin
@SuppressWarnings("unused")
public class SRPMixinsVoiceChatPlugin implements VoicechatPlugin {

    @Override
    public String getPluginId() {
        return "srpmixins_vc";
    }

    @Override
    public void initialize(VoicechatApi api) {
        VoicechatPlugin.super.initialize(api);
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        if(ConfigHandler.modcompat.voicechat.enableVoiceChatCompat) {
            registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophonePacket);
            registration.registerEvent(PlayerDisconnectedEvent.class, this::onPlayerDisconnected);
        }
    }

    private static final Map<UUID, OpusDecoder> decoders = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> meanVolumes = new ConcurrentHashMap<>();
    private static boolean useJavaDecoder = false;

    /**
     * SVC's native decoder init references JNA outside its own fallback try/catch, so it throws NoClassDefFoundError
     * on dedicated servers that have natives enabled, since JNA only ships with the client. Fall back to SVC's pure-Java decoder in that case.
     */
    private static OpusDecoder createDecoder(MicrophonePacketEvent event) {
        if(!useJavaDecoder) {
            try {
                return event.getVoicechat().createDecoder();
            } catch(Throwable t) {
                useJavaDecoder = true;
                Tags.LOGGER.warn("Failed to create Simple Voice Chat opus decoder, falling back to java decoder", t);
            }
        }
        return new JavaOpusDecoderImpl(48000, 960);
    }

    public void onPlayerDisconnected(PlayerDisconnectedEvent event) {
        OpusDecoder decoder = decoders.remove(event.getPlayerUuid());
        if(decoder != null) decoder.close();
        meanVolumes.remove(event.getPlayerUuid());
    }

    public void onMicrophonePacket(MicrophonePacketEvent event) {
        if(event.getSenderConnection() == null) return;
        EntityPlayer player = (EntityPlayer) event.getSenderConnection().getPlayer().getPlayer();

        OpusDecoder decoder = decoders.computeIfAbsent(player.getUniqueID(), uuid -> createDecoder(event));
        short[] decoded = decoder.decode(event.getPacket().getOpusEncodedData());
        double maxLvl = AudioUtils.getHighestAudioLevel(decoded);

        double oldVol =  meanVolumes.getOrDefault(player.getUniqueID(), 0.);
        double newVol = 0.9 * oldVol + 0.1 * maxLvl; //rolling avg
        meanVolumes.put(player.getUniqueID(), newVol);

        if(newVol < ConfigHandler.modcompat.voicechat.voiceChatThreshold) return;
        if(player.world.getTotalWorldTime() % 20 != 0) return;

        for(EntityParasiteBase entity : player.world.getEntitiesWithinAABB(EntityParasiteBase.class, player.getEntityBoundingBox().grow(ConfigHandler.modcompat.voicechat.voiceChatThreshold))) {
            entity.setAttackTarget(player);
            entity.addPotionEffect(new PotionEffect(ModPotions.hunting, 100, 0, false, false));
        }

        // TODO: notify player somehow less intrusively if they choose to fight
        if(ConfigHandler.modcompat.voicechat.voiceChatNotify)
            player.sendStatusMessage(new TextComponentString("They can hear you").setStyle(new Style().setColor(TextFormatting.GOLD)), true);
    }
}
