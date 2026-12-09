package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.PhasePointsConfig;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityPAdapted.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = true,
        name = PhasePointsConfig.ADAPTED_DESPAWN_PENALTY_FIRST_PHASE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class AdaptedPenaltyPhaseLock extends Entity {
    public AdaptedPenaltyPhaseLock(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = "despawnEntity",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;valueEvolutionDespawn:I", remap = false)
    )
    private int srpmixins_phaseLockMixin(int original, @Local SRPSaveData data) {
        int startPhase = ConfigHandler.tweaks.phases.points.adaptedDespawnPenaltyPhase;
        if (data.getEvolutionPhase(this.world.provider.getDimension()) < startPhase)
            return 0;

        //Default behavior
        return original;
    }
}