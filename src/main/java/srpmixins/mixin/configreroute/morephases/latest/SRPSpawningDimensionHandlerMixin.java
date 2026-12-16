package srpmixins.mixin.configreroute.morephases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(SRPSpawning.DimensionHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPSpawningDimensionHandlerMixin {
    @WrapMethod(method = "canSpawninPhase", remap = false)
    private static boolean srpmixins_canSpawninPhase(int phase, int developmentLevel, EntityParasiteBase parasite, Operation<Boolean> original) {
        if (phase < 0 || phase > ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase) return false;
        byte type = parasite.getParasiteType();
        return ConfigHandler.tweaks.phases.morePhases.get(phase).minParasiteId < type && type < ConfigHandler.tweaks.phases.morePhases.get(phase).maxParasiteId;
    }
}
