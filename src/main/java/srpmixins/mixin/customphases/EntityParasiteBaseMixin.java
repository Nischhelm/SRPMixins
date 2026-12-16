package srpmixins.mixin.customphases;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EntityParasiteBase.class)
public abstract class EntityParasiteBaseMixin extends Entity {
    public EntityParasiteBaseMixin(World worldIn) {
        super(worldIn);
    }

    @Redirect(
            method="onKillEntity",
            at=@At(value="INVOKE",target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    public SRPSaveData srpmixins_getPlayerData(World world){
        return SRPSaveDataInterface.get(world,null,this.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }

    @Redirect(
            method="onDeath",
            at=@At(value="INVOKE",target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    public SRPSaveData srpmixins_getPlayerData2(World world){
        return SRPSaveDataInterface.get(world,null,this.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }

    @Redirect(
            method="onDeathUpdateOG",
            at=@At(value="INVOKE",target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap=false
    )
    public SRPSaveData srpmixins_getPlayerData3(World world){
        return SRPSaveDataInterface.get(world,null,this.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @Redirect(
            method="onInitialSpawn",
            at=@At(value="INVOKE",target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    public SRPSaveData srpmixins_getPlayerData4(World world){
        return SRPSaveDataInterface.get(world,null,this.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }
}