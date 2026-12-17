package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//@Pseudo as EntityLeer only exists in SRP 1.10+, which also means the target method isn't remapped, so both names are listed
@Pseudo
@SRPVersions(since = "1.10.5")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityLeer")
public abstract class EntityLeerMixin extends Entity {
    public EntityLeerMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = {"onKillEntity", "func_70074_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original) {
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }
}
