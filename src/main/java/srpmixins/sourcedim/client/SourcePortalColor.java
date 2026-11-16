package srpmixins.sourcedim.client;

import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import srpmixins.registry.ModBlocks;

/** Tints the (purple) vanilla portal texture of the source portal into a dark blood red. */
@Mod.EventBusSubscriber(value = Side.CLIENT)
public class SourcePortalColor {
    private static final int COLOR = 0xB01818;

    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler((state, world, pos, tintIndex) -> COLOR, ModBlocks.SOURCE_PORTAL);
    }
}
