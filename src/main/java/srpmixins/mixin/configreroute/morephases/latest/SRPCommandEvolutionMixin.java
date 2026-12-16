package srpmixins.mixin.configreroute.morephases.latest;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.config.providers.MorePhasesConfigProvider;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.2")
@Mixin(SRPCommandEvolution.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPCommandEvolutionMixin {
    @WrapMethod(method = "getVectorPointCap", remap = false)
    private static int srpmixins_getVectorPointCap(int phase, Operation<Integer> original){
        return (int) MorePhasesConfigProvider.getLatestValue(phase, s -> s.vectorPointCap, p -> original.call(p));
    }

    @WrapMethod(method = "getVectorHealthBonus", remap = false)
    private static int srpmixins_getVectorHealthBonus(int phase, Operation<Integer> original){
        return (int) MorePhasesConfigProvider.getLatestValue(phase, s -> s.vectorHealthBonus, p -> original.call(p));
    }
}
