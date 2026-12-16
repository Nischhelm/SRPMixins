package srpmixins.mixin.modcompat.overlast.hudrender;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.overlast.gui.RenderHUD;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.modcompat.OverLastCompatConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(RenderHUD.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = OverLastCompatConfig.DIR, defaultEnabled = false,
        name = OverLastCompatConfig.HUD_WITHOUT_POINTS
)
@MixinConfig.CompatHandling(
        modid = "overlast",
        desired = true,
        reason = "Mod Compat for OverLast, requires OverLast"
)
public abstract class RenderHUDMixin_NoPoints {
    @WrapWithCondition(
            method = "renderOverlay",
            at = @At(value = "INVOKE", target = "Lcom/overlast/gui/RenderHUD;drawCenteredString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V")
    )
    private boolean srpmixins_removePointString(RenderHUD instance, FontRenderer fontRendererIn, String text, int x, int y, int color){
        return false;
    }
}
