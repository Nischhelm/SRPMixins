package srpmixins.mixin.phaseresetfix.srpsavedata;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.PhaseFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityPAdapted.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhaseFixes.DIR, defaultEnabled = true,
        name = PhaseFixes.FIX_PHASE_RESETS
)
public abstract class EntityPAdaptedMixin extends Entity {
    public EntityPAdaptedMixin(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = "despawnEntity",
            at = @At(value= "FIELD",target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;useEvolution:Z", remap = false)
    )
    private boolean srpmixins_fixPhaseReset(boolean original){
        return !this.world.isRemote && original;
    }
}