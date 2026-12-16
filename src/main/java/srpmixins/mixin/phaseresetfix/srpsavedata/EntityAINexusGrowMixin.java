package srpmixins.mixin.phaseresetfix.srpsavedata;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.PhaseFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityAINexusGrow.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhaseFixes.DIR, defaultEnabled = true,
        name = PhaseFixes.FIX_PHASE_RESETS
)
public abstract class EntityAINexusGrowMixin {
    @Shadow(remap = false) @Final private EntityPStationaryArchitect parent;

    @ModifyExpressionValue(
            method = "checkPhase",
            at = @At(value="FIELD",target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;useEvolution:Z"),
            remap = false
    )
    private boolean srpmixins_fixPhaseReset(boolean original){
        return !parent.getEntityWorld().isRemote && original;
    }
}