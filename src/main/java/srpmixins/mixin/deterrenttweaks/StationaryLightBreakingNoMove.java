package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIBlockLight;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.pathfinding.PathNavigate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.InfestationFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(EntityAIBlockLight.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationFixes.DIR, defaultEnabled = true,
        name = InfestationFixes.FIX_STATIONARY_PARASITES_WALKING_TO_LIGHTS
)
public abstract class StationaryLightBreakingNoMove {
    @Shadow(remap = false) @Final private EntityParasiteBase parent;

    @WrapOperation(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/pathfinding/PathNavigate;tryMoveToXYZ(DDDD)Z")
    )
    private boolean srpmixins_stationaryDontWalkToLights(PathNavigate navigator, double x, double y, double z, double speed, Operation<Boolean> original) {
        if (this.parent instanceof EntityPStationary) return false;
        return original.call(navigator, x, y, z, speed);
    }
}
