package srpmixins.mixin.parabiome;

import fermiumbooter.annotations.MixinConfig;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.sourcedim.client.SourceDimFog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.client.FogRendererAccess;
import srpmixins.client.SRPFog;
import srpmixins.handlers.FogDensityHandler;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EntityRenderer.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.SMOOTH_PARASITIC_BIOME_FOG
)
public abstract class SRPFogRendererMixin implements FogRendererAccess {
    @Unique
    private boolean srpmixins$ambientFog;

    @Override
    public void srpmixins$setAmbientFog(boolean ambientFog) {
        srpmixins$ambientFog = ambientFog;
    }

    @Inject(method = "setupFog", at = @At("HEAD"))
    private void srpmixins$resetFogContext(int startCoords, float partialTicks, CallbackInfo ci) {
        srpmixins$ambientFog = false;
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void srpmixins$composeAmbientFog(int startCoords, float partialTicks, CallbackInfo ci) {
        if (!srpmixins$ambientFog) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null) return;
        //Scaling both keeps the fade-in progress and makes the fog itself thicker or thinner
        float multiplier = SourceDimFog.densityMultiplier();
        float density = SRPFog.State.density() * multiplier;
        if (density > 0.0F) SRPFog.applyAmbientFog((EntityRenderer) (Object) this, density, FogDensityHandler.maxDensity(mc.world) * multiplier);
    }
}
