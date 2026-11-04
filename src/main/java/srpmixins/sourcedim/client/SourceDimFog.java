package srpmixins.sourcedim.client;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import srpmixins.client.SRPFog;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.biomes.SourceBiomes;

/**
 * Per-biome fog in the source dimension, on top of SRP's parasite fog: some biomes tint it
 * ({@link SourceBiomes.Settings#fogColor}) or thin it out ({@link SourceBiomes.Settings#fogDensity}).
 * Color and density ease towards the biome the player is in, so crossing a biome border fades instead of snapping.
 */
@Mod.EventBusSubscriber(value = Side.CLIENT)
public class SourceDimFog {

    /** Share of the way to the target color/density covered per tick. 0.04 takes about 2-3 seconds. */
    private static float easing() {
        return (float) SRPMixinsConfigHandler.tweaks.sourcedim.atmosphere.fogTransitionSpeed;
    }

    private static float red, green, blue;
    /** How much of the biome color is applied, 0 for biomes without their own color. */
    private static float colorWeight = 0.0F;
    private static float density = 1.0F;
    private static boolean inSource = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !SRPMixinsConfigHandler.tweaks.sourcedim.isEnabled) return;
        Minecraft mc = Minecraft.getMinecraft();
        inSource = mc.world != null && mc.player != null && SRPWorldProvider.isSourceDimension(mc.world);
        if (!inSource) {
            colorWeight = 0.0F;
            density = 1.0F;
            return;
        }

        SourceBiomes.Settings biome = SourceBiomes.settings(mc.world.getBiome(new BlockPos(mc.player)));
        float targetWeight = biome.fogColor >= 0 ? 1.0F : 0.0F;
        if (biome.fogColor >= 0) {
            float r = (biome.fogColor >> 16 & 255) / 255.0F, g = (biome.fogColor >> 8 & 255) / 255.0F, b = (biome.fogColor & 255) / 255.0F;
            //Coming from a biome without its own color: start at the new color, the weight does the fading
            if (colorWeight < 0.01F) {
                red = r;
                green = g;
                blue = b;
            }
            red += (r - red) * easing();
            green += (g - green) * easing();
            blue += (b - blue) * easing();
        }
        colorWeight += (targetWeight - colorWeight) * easing();
        density += ((float) biome.fogDensity - density) * easing();
    }

    /** Runs after SRP's own fog color, and blends it towards the biome's color. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (!inSource || colorWeight < 0.001F) return;
        //Only as strong as SRP's fog itself is, so it fades with it
        float weight = colorWeight * SRPFog.Transition.colorWeight(SRPFog.State.density(), SRPConfigWorld.biomeFogDensity);
        event.setRed(event.getRed() + (red - event.getRed()) * weight);
        event.setGreen(event.getGreen() + (green - event.getGreen()) * weight);
        event.setBlue(event.getBlue() + (blue - event.getBlue()) * weight);
    }

    /** Multiplier for SRP's fog density, used by the fog renderer. */
    public static float densityMultiplier() {
        return inSource ? density : 1.0F;
    }
}
