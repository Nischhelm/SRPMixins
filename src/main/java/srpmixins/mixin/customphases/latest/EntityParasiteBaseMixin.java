package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(EntityParasiteBase.class)
public abstract class EntityParasiteBaseMixin extends Entity {
    public EntityParasiteBaseMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = {"onKillEntity", "onDeath"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    private SRPSaveData srpmixins_getPlayerData_addPoints(World world, int id, Operation<SRPSaveData> original) {
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }

    @WrapOperation(
            method = "onInitialSpawn",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    private SRPSaveData srpmixins_getPlayerData_getPhase(World world, int id, Operation<SRPSaveData> original) {
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "onDeathUpdateOG",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_getPhaseDeath(World world, int id, Operation<SRPSaveData> original) {
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }
}
