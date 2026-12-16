package srpmixins.mixin.phasepointfixes.lures;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.fixes.LureFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityParasiticScent.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = LureFixes.DIR, defaultEnabled = true,
        name = LureFixes.FIX_CARCASS_SCENT_LEVEL
)
public abstract class CarcassScentLvlFix {
    @Shadow(remap = false) public abstract void increaseDanger(int in, boolean plus);

    @Inject(method = "setScentLevel", at = @At(value = "TAIL"), remap = false)
    private void srpmixins_fixScentLvl(int scentLvl, CallbackInfo ci){
        this.increaseDanger(SRPConfigProvider.getScentPoints(scentLvl), false);
    }
}
