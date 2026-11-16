package srpmixins.registry;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.SRPMixins;

@Mod.EventBusSubscriber
public class ModSounds {
    /** SRP's node/colony warning sounds, reversed and fading out: played when a root dies. */
    public static final SoundEvent NODE_DEATH = create("node_death");
    public static final SoundEvent COLONY_DEATH = create("colony_death");

    private static SoundEvent create(String name) {
        ResourceLocation id = new ResourceLocation(SRPMixins.MODID, name);
        return new SoundEvent(id).setRegistryName(id);
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(NODE_DEATH, COLONY_DEATH);
    }
}
