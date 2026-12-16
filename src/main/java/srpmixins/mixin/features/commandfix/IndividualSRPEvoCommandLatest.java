package srpmixins.mixin.features.commandfix;

import com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.CustomPhasesConfig;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.Arrays;
import java.util.HashSet;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(value = SRPCommandEvolution.class, priority = 1001)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CustomPhasesConfig.DIR, defaultEnabled = true,
        name = CustomPhasesConfig.MODIFY_SRPEVOLUTION_COMMAND
)
public abstract class IndividualSRPEvoCommandLatest {
    @Unique private static final HashSet<String> srpmixins$cmdsWithValue = new HashSet<>(Arrays.asList("addpoints", "setcooldown", "addcooldown", "set_evolutionloss", "set_evolutiongaining"));

    //Every subcommand uses this world, so a given dimension or player switches the whole command over
    @ModifyExpressionValue(
            method = "execute",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/command/ICommandSender;getEntityWorld()Lnet/minecraft/world/World;")
    )
    private World srpmixins_targetWorld(
            World senderWorld,
            @Local(argsOnly = true) MinecraftServer server,
            @Local(argsOnly = true) String[] args,
            @Share("player") LocalRef<EntityPlayerMP> targetPlayer
    ) {
        if (senderWorld.isRemote || args.length <= 1) return senderWorld;
        int ind = srpmixins$getTargetIndex(args);

        Integer dimId = null;
        String playerName = null;
        if (args.length > ind) {
            try {
                dimId = Integer.parseInt(args[ind]);
            } catch (NumberFormatException e) {
                playerName = args[ind];
            }
        }
        if (args.length > ind + 1) playerName = args[ind + 1];

        EntityPlayerMP player = playerName == null ? null : server.getPlayerList().getPlayerByUsername(playerName);
        targetPlayer.set(player);

        if (dimId != null && DimensionManager.isDimensionRegistered(dimId)) return server.getWorld(dimId);
        if (player != null) return player.world;
        return senderWorld;
    }

    @Unique
    private static int srpmixins$getTargetIndex(String[] args) {
        //setphase takes an optional generation, which always comes first
        if (args[0].equals("setphase")) return args.length > 2 && srpmixins$isInt(args[2]) ? 3 : 2;
        return srpmixins$cmdsWithValue.contains(args[0]) ? 2 : 1;
    }

    @Unique
    private static boolean srpmixins$isInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @WrapOperation(
            method = "execute",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false)
    )
    private SRPSaveData srpmixins_targetPlayerData(World world, int id, Operation<SRPSaveData> original, @Share("player") LocalRef<EntityPlayerMP> targetPlayer) {
        EntityPlayerMP player = targetPlayer.get();
        if (player == null) return original.call(world, id);
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.MULTIPLE_PLAYER);
    }

    //setphase without generation but with a player name would otherwise complain about an invalid generation, after the phase already changed
    @WrapOperation(
            method = "execute",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/network/SRPCommandEvolution;msg(Lnet/minecraft/command/ICommandSender;Ljava/lang/String;[Ljava/lang/Object;)V", remap = false)
    )
    private void srpmixins_noGenerationError(ICommandSender sender, String key, Object[] msgArgs, Operation<Void> original, @Local(argsOnly = true) String[] args) {
        if (key.equals("command.srpevolution.setphase.error.invalid_arg_evo")) original.call(sender, "command.srpevolution.setphase.changed_phase", new Object[]{args[1]});
        else original.call(sender, key, msgArgs);
    }
}
