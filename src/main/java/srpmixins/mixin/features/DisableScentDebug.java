package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.PrintStream;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityParasiticScent.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.DISABLE_SCENT_DEBUG
)
public abstract class DisableScentDebug {
    @WrapWithCondition(
            method = "onCollideWithPlayer",
            at = @At(value = "INVOKE", target = "Ljava/io/PrintStream;println(Ljava/lang/String;)V")
    )
    private boolean srpmixins_disableScentCollideDebug(PrintStream instance, String x) {
        //no op if disabled
        return false;
    }

    @WrapWithCondition(
            method = "placeWaves",
            at = @At(value = "INVOKE", target = "Ljava/io/PrintStream;println(Ljava/lang/String;)V"),
            remap = false
    )
    private boolean srpmixins_disableScentHitboxDebug(PrintStream instance, String x){
        //no op if disabled
        return false;
    }
}