package srpmixins.mixin.modcompat.srpdeepseadanger.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import energon.srpdeepseadanger.entity.monster.deterrent.nexus.EntityVeru;
import energon.srpdeepseadanger.entity.monster.deterrent.nexus.EntityVeruSII;
import energon.srpdeepseadanger.entity.monster.deterrent.nexus.EntityVeruSIII;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin({EntityVeru.class, EntityVeruSII.class, EntityVeruSIII.class})
public abstract class EntityVeruMixin extends Entity {
    public EntityVeruMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = "getGrowChance",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original){
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }
}
