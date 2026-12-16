package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//SRP 1.9.21's architect doesn't override onDeath, so it isn't remapped and both names are listed
@SRPVersions(since = "1.10.0")
@Mixin(EntityPStationaryArchitect.class)
public abstract class EntityPStationaryArchitectMixin extends Entity {
    public EntityPStationaryArchitectMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = {"onDeath", "func_70645_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;getRSchance(Lnet/minecraft/world/World;)D", remap = false),
            remap = false
    )
    private double srpmixins_getRSChanceAtPos(World world, Operation<Double> original) {
        return CustomPhaseContext.at(this.getPosition(), () -> original.call(world));
    }
}
