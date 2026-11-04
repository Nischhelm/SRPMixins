package srpmixins.mixin.morescents;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.config.providers.SRPMobConfigProvider;

@Mixin(EntityParasiticScent.class)
public abstract class EntityParasiticScentMixin_MoreScents {
    @Shadow(remap = false) private int dangerToUs;
    @Shadow(remap = false) private byte scentLevel;
    @Shadow(remap = false) private int maxmob;
    @Shadow(remap = false) private int minmob;
    @Shadow(remap = false) private int maxwave;
    @Shadow(remap = false) private int minwave;

    // After SRP computes its default wave/mob numbers, override from More Scents if enabled
    @Inject(method = "updateScentOLevel", at = @At("HEAD"), cancellable = true, remap = false)
    private void srpmixins_overrideWaveSizes(CallbackInfo ci) {
        for (byte scentPhase = SRPMixinsConfigHandler.tweaks.scents.maxScentLevel; scentPhase >= 0; scentPhase--) {
            if (this.dangerToUs >= SRPMixinsConfigHandler.tweaks.scents.get(scentPhase).pointsRequired) {
                this.scentLevel = scentPhase;
                this.maxmob = SRPMixinsConfigHandler.tweaks.scents.get(scentPhase).maxMobs;
                this.minmob = SRPMixinsConfigHandler.tweaks.scents.get(scentPhase).minMobs;
                this.maxwave = SRPMixinsConfigHandler.tweaks.scents.get(scentPhase).maxWaves;
                this.minwave = SRPMixinsConfigHandler.tweaks.scents.get(scentPhase).minWaves;

                ci.cancel();
                return;
            }
        }
    }
}
