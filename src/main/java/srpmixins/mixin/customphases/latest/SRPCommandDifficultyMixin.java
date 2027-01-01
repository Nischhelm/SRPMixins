package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//The Doomsday status shows the clock of the player using the command, the settings themselves are dimension wide.
//Both method names are listed as SRPCommandDifficulty doesn't exist in the SRP version the refmap is made with
@Pseudo
@SRPVersions(since = "1.10.11")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.network.SRPCommandDifficulty")
public abstract class SRPCommandDifficultyMixin {
    @ModifyReceiver(
            method = {"execute", "func_184881_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;ticksToClockPhase(Lnet/minecraft/world/World;)I"),
            remap = false
    )
    private SRPSaveData srpmixins_playerCountdown(SRPSaveData data, World world, @Local(argsOnly = true) ICommandSender sender) {
        return srpmixins$getPlayerData(data, sender);
    }

    @ModifyReceiver(
            method = {"execute", "func_184881_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getGeneration(I)B"),
            remap = false
    )
    private SRPSaveData srpmixins_playerGeneration(SRPSaveData data, int dimension, @Local(argsOnly = true) ICommandSender sender) {
        return srpmixins$getPlayerData(data, sender);
    }

    @ModifyReceiver(
            method = {"execute", "func_184881_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getEvolutionPhase(I)B"),
            remap = false
    )
    private SRPSaveData srpmixins_playerPhase(SRPSaveData data, int dimension, @Local(argsOnly = true) ICommandSender sender) {
        return srpmixins$getPlayerData(data, sender);
    }

    @ModifyReceiver(
            method = {"execute", "func_184881_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;getDeveLevel()I"),
            remap = false
    )
    private SRPSaveData srpmixins_playerDevelopment(SRPSaveData data, @Local(argsOnly = true) ICommandSender sender) {
        return srpmixins$getPlayerData(data, sender);
    }

    @Unique
    private static SRPSaveData srpmixins$getPlayerData(SRPSaveData data, ICommandSender sender) {
        if (!CustomPhaseModes.playerPhases() || !(sender.getCommandSenderEntity() instanceof EntityPlayer)) return data;
        EntityPlayer player = (EntityPlayer) sender.getCommandSenderEntity();
        return SRPSaveDataInterface.get(player.world, player, null, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }
}
