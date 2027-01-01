package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//The countdown shows the clock of the player seeing it
@Pseudo
@SRPVersions(since = "1.10.11")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.util.handlers.DoomsdayClockEvents")
public abstract class DoomsdayClockEventsMixin {
    @WrapOperation(
            method = "onPlayerTick",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private static SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) TickEvent.PlayerTickEvent event) {
        if (!CustomPhaseModes.playerPhases()) return original.call(world, id);
        return SRPSaveDataInterface.get(world, event.player, null, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }
}
