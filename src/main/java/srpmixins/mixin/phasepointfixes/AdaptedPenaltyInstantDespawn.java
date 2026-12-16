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
import srpmixins.config.folders.fixes.PhaseFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityPAdapted.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhaseFixes.DIR, defaultEnabled = true,
        name = PhaseFixes.FIX_ADAPTED_PENALTY_ON_INSTANT_DESPAWN
)
public abstract class AdaptedPenaltyInstantDespawn extends Entity {

    public AdaptedPenaltyInstantDespawn(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = "despawnEntity",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;valueEvolutionDespawn:I", remap = false)
    )
    private int srpmixins_instantDespawnFix(int original, @Local SRPSaveData data) {
        //Fix for fast penalty points from adapteds despawning instantly after spawn
        if(this.ticksExisted < 5) return 0;

        //Default behavior
        return original;
    }
}