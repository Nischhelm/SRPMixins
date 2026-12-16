package srpmixins.mixin.parabiome;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.client.FogRendererAccess;
import srpmixins.client.SRPFog;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ForgeHooksClient.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.SMOOTH_PARASITIC_BIOME_FOG
)
public abstract class SRPFogContextMixin {
    @ModifyReturnValue(method = "getFogDensity", at = @At("RETURN"), remap = false)
    private static float srpmixins$captureFogContext(float original, EntityRenderer renderer, Entity entity, IBlockState state, float partialTicks, float density) {
        ((FogRendererAccess) renderer).srpmixins$setAmbientFog(original < 0.0F && SRPFog.canApplyFog(entity, state));
        return original;
    }
}
