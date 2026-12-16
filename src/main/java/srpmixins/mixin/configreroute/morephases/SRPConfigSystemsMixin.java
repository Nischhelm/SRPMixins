package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;

@Mixin(SRPConfigSystems.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPConfigSystemsMixin {
    @ModifyConstant(
            method = "initevolutionConfig",
            constant = @Constant(intValue = 11),
            remap = false
    )
    private static int srpmixins_increaseMaxPhase(int constant){
        return ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase + 1;
    }

    @ModifyConstant(
            method = "initevolutionConfig",
            constant = @Constant(intValue = 9),
            require = 0, //SRP 1.10 has explicit cases for phases 9 and 10
            remap = false
    )
    private static int srpmixins_increaseMaxPhase_fromOld8(int constant){
        return ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase + 1;
    }
}
