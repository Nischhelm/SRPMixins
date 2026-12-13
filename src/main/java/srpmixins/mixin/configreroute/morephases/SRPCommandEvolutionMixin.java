package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPCommandEvolution.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPCommandEvolutionMixin {
    @ModifyConstant(
            method = "execute",
            constant = @Constant(intValue = 11)
    )
    private int srpmixins_modifyMaxPhase(int constant){
        return ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase + 1;
    }

    @WrapMethod(method = "getNeededPoints", remap = false)
    private static int srpmixins_getNeededPoints(byte phase, Operation<Integer> original){
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return 0;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).points;
    }
}
