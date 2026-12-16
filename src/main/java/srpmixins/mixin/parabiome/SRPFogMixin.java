package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import srpmixins.Tags;
import srpmixins.client.SRPFog;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.handlers.FogDensityHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.SMOOTH_PARASITIC_BIOME_FOG
)
public abstract class SRPFogMixin {
    //SRP hard-switches to the parasite fog color above 20% density. Instead, gradually blend from the current fog color (vanilla or other mods) to the parasite color as density rises
    @WrapMethod(method = "onEvent(Lnet/minecraftforge/client/event/EntityViewRenderEvent$FogColors;)V", remap = false)
    private void srpmixins$blendFogColor(EntityViewRenderEvent.FogColors event, Operation<Void> original) {
        if (SRPFog.canApplyFog(event.getEntity(), event.getState())) {
            float weight = SRPFog.Transition.colorWeight(SRPFog.State.density(), FogDensityHandler.maxDensity(event.getEntity().world));
            event.setRed(event.getRed() + (SRPConfigWorld.biomeFogRed / 255.0F - event.getRed()) * weight);
            event.setGreen(event.getGreen() + (SRPConfigWorld.biomeFogGreen / 255.0F - event.getGreen()) * weight);
            event.setBlue(event.getBlue() + (SRPConfigWorld.biomeFogBlue / 255.0F - event.getBlue()) * weight);
        }
        //don't run original
    }

    @WrapMethod(method = "onEvent(Lnet/minecraftforge/client/event/EntityViewRenderEvent$FogDensity;)V", remap = false)
    private void srpmixins$useAmbientDensity(EntityViewRenderEvent.FogDensity event, Operation<Void> original) {
        //don't run original
    }

}
