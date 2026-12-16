package srpmixins.mixin.modcompat.overlast.customphases.full;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.overlast.handlers.EventFinalBattle;
import com.overlast.season.WorldSeason;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EventFinalBattle.class)
public abstract class EventFinalBattleMixin {
    @WrapOperation(
            method = {"onEvoPurifier", "onEvoRemove"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, Operation<SRPSaveData> original, @Share("saveddata") LocalRef<SRPSaveData> savedData){
        //just to keep calcs low we share it
        if(savedData.get() == null)
            savedData.set(SRPSaveDataInterface.get(world, null, new BlockPos(WorldSeason.getBattlePosX(), WorldSeason.getBattlePosY(), WorldSeason.getBattlePosZ()), EnumSRPSaveDataMethod.MULTIPLE_PLAYER));
        return savedData.get();
    }
}
