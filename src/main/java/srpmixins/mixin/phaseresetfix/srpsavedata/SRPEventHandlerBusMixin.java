package srpmixins.mixin.phaseresetfix.srpsavedata;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.PhaseFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhaseFixes.DIR, defaultEnabled = true,
        name = PhaseFixes.FIX_PHASE_RESETS
)
public abstract class SRPEventHandlerBusMixin {

    @Inject(
            method="entityPlayer",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    public void srpmixins_fixPhaseReset(PlayerInteractEvent.EntityInteractSpecific event, CallbackInfo ci){
        ci.cancel();
    }
}