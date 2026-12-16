package srpmixins.mixin.modcompat.overlast.customphases.full.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.overlast.season.DailyRadio;
import com.overlast.season.WorldSeason;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin({
        DailyRadio.class,
        WorldSeason.class
})
public abstract class WorldSeason_DailyRadioMixin {
    //ordinal 0: DailyRadio also has the randomly picked TargetPlayer
    @WrapOperation(
            method = "onPlayerUpdate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original, @Local(ordinal = 0) EntityPlayer player){
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.GET_PHASE);
    }
}
