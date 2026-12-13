package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityAINexusGrow.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class EntityAINexusGrowMixin {
    @Shadow(remap = false) private boolean canGrow;
    @Shadow(remap = false) private byte venkrolCurrentStage;
    @Shadow(remap = false) @Final private EntityPStationaryArchitect parent;

    @ModifyExpressionValue(
            method = "checkPhase",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getEvolutionPhase(I)B"),
            remap = false
    )
    public byte srpmixins_checkPhase(byte phase, @Cancellable CallbackInfo ci) {
        if(this.venkrolCurrentStage <= 0 || this.venkrolCurrentStage > 3) return phase;

        this.canGrow =
                phase >= 0 && phase <= ConfigHandler.tweaks.phases.morePhases.maxEvolutionPhase &&
                this.parent.getRNG().nextFloat() >= ConfigHandler.tweaks.phases.morePhases.get(phase).getNexusGrowStunChance(this.venkrolCurrentStage);

        ci.cancel();
        return phase;
    }
}
