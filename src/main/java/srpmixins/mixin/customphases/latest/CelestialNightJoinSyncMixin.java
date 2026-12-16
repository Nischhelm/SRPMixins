package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import srpmixins.util.customphasemechanics.CelestialPhases;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.1")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.network.CelestialNightJoinSync")
public abstract class CelestialNightJoinSyncMixin {
    @WrapMethod(method = "sync", remap = false)
    private static void srpmixins_syncPlayerPhase(EntityPlayerMP player, Operation<Void> original) {
        if (player.world == null || player.world.isRemote) return;
        CelestialPhases.sync(player);
    }
}
