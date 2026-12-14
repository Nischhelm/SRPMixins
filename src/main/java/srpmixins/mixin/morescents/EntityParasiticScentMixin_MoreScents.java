package srpmixins.mixin.morescents;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MoreScentsConfig;

@Mixin(EntityParasiticScent.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MoreScentsConfig.DIR, defaultEnabled = false,
        name = MoreScentsConfig.ENABLE_MORE_SCENTS
)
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
        for (byte scentPhase = ConfigHandler.tweaks.scents.maxScentLevel; scentPhase >= 0; scentPhase--) {
            if (this.dangerToUs >= ConfigHandler.tweaks.scents.get(scentPhase).pointsRequired) {
                this.scentLevel = scentPhase;
                this.maxmob = ConfigHandler.tweaks.scents.get(scentPhase).maxMobs;
                this.minmob = ConfigHandler.tweaks.scents.get(scentPhase).minMobs;
                this.maxwave = ConfigHandler.tweaks.scents.get(scentPhase).maxWaves;
                this.minwave = ConfigHandler.tweaks.scents.get(scentPhase).minWaves;

                ci.cancel();
                return;
            }
        }
    }
}
