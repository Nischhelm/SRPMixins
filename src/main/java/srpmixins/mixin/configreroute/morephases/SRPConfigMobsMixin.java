package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPConfigMobs.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPConfigMobsMixin {
    @ModifyConstant(
            method = "initmudoConfig",
            constant = @Constant(intValue = 9),
            remap = false
    )
    private static int srpmixins_increaseMaxPhase(int constant){
        return ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase + 1;
    }
}
