package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.PhasePointsConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.9")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = false,
        name = PhasePointsConfig.PHASELOCKED_NODE_COLONY_BONUSES
)
public abstract class SRPEventHandlerBusMixin_NodeColonyLock {
    @ModifyArg(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/handlers/SRPEventHandlerBus;applyColony(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;I)V"),
            index = 1,
            remap = false
    )
    private int srpmixins_lockColonyBonuses(int colonyPoints, @Local(argsOnly = true) EntityParasiteBase entity, @Local SRPSaveData dataS) {
        return dataS.getEvolutionPhase(entity.world.provider.getDimension()) < SRPConfigSystems.evolutionColonyUnlock ? 0 : colonyPoints;
    }

    @ModifyArg(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/handlers/SRPEventHandlerBus;applyNode(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;I)V"),
            index = 1,
            remap = false
    )
    private int srpmixins_lockNodeBonuses(int nodePoints, @Local(argsOnly = true) EntityParasiteBase entity, @Local SRPSaveData dataS) {
        return dataS.getEvolutionPhase(entity.world.provider.getDimension()) < SRPConfigSystems.evolutionNodeUnlock ? 0 : nodePoints;
    }
}
