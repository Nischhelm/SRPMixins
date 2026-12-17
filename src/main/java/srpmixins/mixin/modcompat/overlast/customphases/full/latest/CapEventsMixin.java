package srpmixins.mixin.modcompat.overlast.customphases.full.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//Sets the player for the OverUtil calls in the player handlers
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(targets = "com.overlast.cap.CapEvents")
public abstract class CapEventsMixin {
    @WrapMethod(method = "onPlayerLogsIn", remap = false)
    private void srpmixins_setContextPlayer_login(PlayerEvent.PlayerLoggedInEvent event, Operation<Void> original){
        CustomPhaseContext.forPlayer(event.player, () -> original.call(event));
    }

    @WrapMethod(method = "onPlayerRespawn", remap = false)
    private void srpmixins_setContextPlayer_respawn(PlayerEvent.PlayerRespawnEvent event, Operation<Void> original){
        CustomPhaseContext.forPlayer(event.player, () -> original.call(event));
    }

    @WrapMethod(method = "onPlayerUpdate", remap = false)
    private void srpmixins_setContextPlayer_update(LivingEvent.LivingUpdateEvent event, Operation<Void> original){
        if(event.getEntityLiving() instanceof EntityPlayer) CustomPhaseContext.forPlayer((EntityPlayer) event.getEntityLiving(), () -> original.call(event));
        else original.call(event);
    }

    @WrapOperation(
            method = "onPlayerUpdate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original, @Local(ordinal = 0) EntityPlayer player){
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.GET_PHASE);
    }
}
