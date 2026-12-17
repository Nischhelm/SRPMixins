package srpmixins.mixin.modcompat.overlast.customphases.full.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.overlast.handlers.EventFinalBattle;
import com.overlast.season.WorldSeason;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.9")
@Mixin(EventFinalBattle.class)
public abstract class EventFinalBattleMixin {
    @WrapOperation(
            method = "onEvoPurifier",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original){
        return SRPSaveDataInterface.get(world, null, srpmixins$battlePos(), EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }

    //Sets the battle position for the OverUtil calls
    @WrapMethod(method = "onFinalBattle", remap = false)
    private void srpmixins_setContextPos_battle(TickEvent.ServerTickEvent event, Operation<Void> original){
        CustomPhaseContext.at(srpmixins$battlePos(), () -> original.call(event));
    }

    @WrapMethod(method = "onEvoRemove", remap = false)
    private void srpmixins_setContextPos_remove(int points, Operation<Void> original){
        CustomPhaseContext.at(srpmixins$battlePos(), () -> original.call(points));
    }

    @Unique
    private static BlockPos srpmixins$battlePos(){
        return new BlockPos(WorldSeason.getBattlePosX(), WorldSeason.getBattlePosY(), WorldSeason.getBattlePosZ());
    }
}
