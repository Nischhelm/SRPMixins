package srpmixins.mixin.modcompat.overlast.hudrender;

import com.overlast.gui.RenderHUD;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.modcompat.OverLastCompatConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(RenderHUD.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = OverLastCompatConfig.DIR, defaultEnabled = true,
        name = OverLastCompatConfig.HUD_GL_STATE_FIX
)
@MixinConfig.CompatHandling(
        modid = "overlast",
        desired = true,
        reason = "Mod Compat for OverLast, requires OverLast",
        warnIngame = false
)
public abstract class GLStateFix {
    @Inject(method = "renderOverlay", at = @At("HEAD"), remap = false)
    public void srpmixins$fixGLState(RenderGameOverlayEvent event, CallbackInfo ci){
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
    }
}
