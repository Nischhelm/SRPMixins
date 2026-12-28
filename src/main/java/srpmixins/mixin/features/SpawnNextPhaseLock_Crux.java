package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.rules.ConversionPathways;
import srpmixins.util.SRPVersions;

//Parasites that explode while burning leave a crux_incomplete
@SRPVersions(since = "1.10.0")
@Mixin(EntityPMalleable.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningTweaks.DIR, defaultEnabled = false,
        name = SpawningTweaks.CONVERSION_PHASE_LOCK_RULES,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class SpawnNextPhaseLock_Crux {

    @WrapOperation(
            method = "selfExplode",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z", remap = true),
            remap = false
    )
    private boolean srpmixins_cruxPhaseLock(World world, Entity crux, Operation<Boolean> original){
        if(ConversionPathways.isPhaseLocked((Entity) (Object) this, "crux_incomplete")) return false;
        return original.call(world, crux);
    }
}
