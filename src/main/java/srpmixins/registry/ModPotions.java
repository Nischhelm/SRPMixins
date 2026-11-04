package srpmixins.registry;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.config.ConfigHandler;
import srpmixins.potion.PotionHunting;

import java.util.UUID;

@Mod.EventBusSubscriber
public class ModPotions {
    public static Potion hunting = new PotionHunting().registerPotionAttributeModifier(SharedMonsterAttributes.FOLLOW_RANGE, UUID.nameUUIDFromBytes("srpmixins_hunting".getBytes()).toString(), ConfigHandler.modcompat.voicechat.voiceChatMaxDistance, 0);

    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<Potion> event) {
        if(ConfigHandler.modcompat.voicechat.enableVoiceChatCompat) event.getRegistry().register(hunting);
    }
}
