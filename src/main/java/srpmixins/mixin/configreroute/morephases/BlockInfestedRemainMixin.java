package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.block.BlockInfestedRemain;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(BlockInfestedRemain.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class BlockInfestedRemainMixin {
    @WrapMethod(method = "getEvoResidue", remap = false)
    private int srpmixins_getEvoResidue(byte phase, Operation<Integer> original) {
        if(phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return -5;
        return ConfigHandler.tweaks.phases.morePhases.get(phase).residueOdds;
    }
}
