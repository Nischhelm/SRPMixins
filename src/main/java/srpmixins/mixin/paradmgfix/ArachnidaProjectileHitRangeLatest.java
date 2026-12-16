package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobTweaks;

import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(EntityProjectilePullball.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobTweaks.DIR, defaultEnabled = true,
        name = MobTweaks.ARACHNIDA_PULL_HIT_RANGE
)
public abstract class ArachnidaProjectileHitRangeLatest extends EntitySRPProjectile {
    public ArachnidaProjectileHitRangeLatest(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = "onUpdate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;")
    )
    private List srpmixins_arachPullballHitscanSize(World instance, Class classEntity, AxisAlignedBB bb, Operation<List> original){
        //Other parasites using pullballs keep SRPs hit range
        if(this.shootingEntity instanceof EntityRanrac)
            bb = this.getEntityBoundingBox().grow(ConfigHandler.tweaks.mobs.primArachPullBallHit);
        else if(this.shootingEntity instanceof EntityRanracAdapted)
            bb = this.getEntityBoundingBox().grow(ConfigHandler.tweaks.mobs.adaArachPullBallHit);
        return original.call(instance, classEntity, bb);
    }
}
