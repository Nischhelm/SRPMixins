package srpmixins.mixin.morescents;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MoreScentsConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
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

    @WrapMethod(method = "updateScentOLevel", remap = false)
    private void srpmixins_overrideWaveSizes(Operation<Void> original) {
        for (byte scentPhase = ConfigHandler.tweaks.scents.maxScentLevel; scentPhase >= 0; scentPhase--) {
            if (this.dangerToUs >= ConfigHandler.tweaks.scents.get(scentPhase).pointsRequired) {
                this.scentLevel = scentPhase;
                this.maxmob = ConfigHandler.tweaks.scents.get(scentPhase).maxMobs;
                this.minmob = ConfigHandler.tweaks.scents.get(scentPhase).minMobs;
                this.maxwave = ConfigHandler.tweaks.scents.get(scentPhase).maxWaves;
                this.minwave = ConfigHandler.tweaks.scents.get(scentPhase).minWaves;
                return;
            }
        }
        original.call();
    }
}
