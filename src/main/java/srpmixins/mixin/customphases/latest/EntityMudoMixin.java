package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityMudo;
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

@SRPVersions(since = "1.10.5")
@Mixin(EntityMudo.class)
public abstract class EntityMudoMixin extends Entity {
    public EntityMudoMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = "onKillEntity",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original) {
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }
}
