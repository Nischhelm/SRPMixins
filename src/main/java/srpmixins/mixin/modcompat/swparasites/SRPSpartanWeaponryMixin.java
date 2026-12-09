package srpmixins.mixin.modcompat.swparasites;

import com.existingeevee.swparasites.SRPSpartanWeaponry;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.modcompat.SWParasitesCompatConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPSpartanWeaponry.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SWParasitesCompatConfig.DIR, defaultEnabled = true,
        name = SWParasitesCompatConfig.IGNORE_DMG_CAP
)
@MixinConfig.CompatHandling(
        modid = "swparasites",
        desired = true,
        reason = "Mod Compat for Scape and Spartan: Parasites, requires Scape and Spartan: Parasites",
        warnIngame = false
)
public class SRPSpartanWeaponryMixin {
    @Inject(
            method = "onLoadComplete",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void srpmixins_cancelOriginalHandling(FMLLoadCompleteEvent event, CallbackInfo ci){
        ci.cancel();
    }
}
