package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import srpmixins.util.customphasemechanics.CelestialPhases;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.celestial.CelestialEventManager")
public abstract class CelestialEventManagerMixin {
    @WrapMethod(method = "syncDim", remap = false)
    private static void srpmixins_syncPerPlayer(World world, int dim, Operation<Void> original) {
        if (world == null || world.isRemote || world.getMinecraftServer() == null) return;
        for (EntityPlayerMP player : world.getMinecraftServer().getPlayerList().getPlayers())
            if (player.world.provider.getDimension() == dim) CelestialPhases.sync(player);
    }
}
