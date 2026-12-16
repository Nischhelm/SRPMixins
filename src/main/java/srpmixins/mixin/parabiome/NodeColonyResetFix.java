package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.NODE_COLONY_REMOVAL_CHECK_FREQUENCY,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public class NodeColonyResetFix {
    @ModifyExpressionValue(
            method = "serverTick",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfig;dayTickValue:I"),
            remap = false
    )
    private int srpmixins_checkMoreOften(int original){
        return ConfigHandler.tweaks.parabiome.nodeColonyResetCheckFrequency;
    }
}
