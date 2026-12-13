package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityParasiteBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class EntityParasiteBaseMixin {
    @Shadow(remap = false) protected double killcount;

    @ModifyExpressionValue(
            method = "onLivingUpdate",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;phaseCreated:B", remap = false)
    )
    private byte srpmixins_addKillCount(byte phase) {
        if(phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase)
            this.killcount += ConfigHandler.tweaks.phases.morePhases.get(phase).killCountPlus;
        return -69; //don't run original code
    }
}
