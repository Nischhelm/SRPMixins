package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPPure;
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

@SRPVersions(since = "1.10.9")
@Mixin(EntityPPure.class)
public abstract class EntityPPureMixin extends Entity {
    public EntityPPureMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = "summonTentacles",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;getRSchance(Lnet/minecraft/world/World;)D", remap = false),
            remap = false
    )
    private double srpmixins_getRSChanceAtPos(World world, Operation<Double> original) {
        return CustomPhaseContext.at(this.getPosition(), () -> original.call(world));
    }
}
