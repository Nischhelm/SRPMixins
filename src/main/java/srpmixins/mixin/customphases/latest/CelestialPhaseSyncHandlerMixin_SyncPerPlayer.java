package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.CelestialPhases;

import java.util.Set;

//SRP 1.10.9 also sends the night start roll to every player in the dimension, players get the events of their own phase instead
@Pseudo
@SRPVersions(since = "1.10.9", until = "1.10.10")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.network.CelestialPhaseSyncHandler")
public abstract class CelestialPhaseSyncHandlerMixin_SyncPerPlayer {
    @WrapMethod(method = "syncDim(Lnet/minecraft/world/World;IIJLjava/util/Set;Ljava/util/Set;)V", remap = false)
    private static void srpmixins_syncPerPlayer(World world, int dim, int phase, long nightIndex, Set<String> active, Set<String> forced, Operation<Void> original) {
        if (world == null || world.isRemote || world.getMinecraftServer() == null) return;
        for (EntityPlayerMP player : world.getMinecraftServer().getPlayerList().getPlayers())
            if (player.dimension == dim) CelestialPhases.sync(player);
    }
}
