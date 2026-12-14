package srpmixins.mixin.customphases.latest;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CelestialPhases;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.10")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.celestial.TwentySevenTentacleManager")
public abstract class TwentySevenTentacleManagerMixin {
    @WrapOperation(
            method = "onTick",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/celestial/CelestialEffectRegistry;getActiveIds(Lnet/minecraft/world/World;)Ljava/util/Set;", remap = false),
            remap = false
    )
    private static Set<String> srpmixins_activeForAnyPlayer(World world, Operation<Set<String>> original) {
        return CelestialPhases.filterForAnyPlayer(world, original.call(world));
    }

    //Tentacles only show up around players that see Twenty-Seven
    @WrapOperation(
            method = "onTick",
            at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;", remap = false),
            remap = false
    )
    private static Object srpmixins_pickPlayerSeeingIt(List<?> players, int index, Operation<Object> original, @Local(argsOnly = true) TickEvent.WorldTickEvent event) {
        List<EntityPlayer> seeing = event.world.playerEntities.stream()
                .filter(p -> !CelestialPhases.filter(event.world, Collections.singleton(CelestialPhases.TWENTY_SEVEN), p, null).isEmpty())
                .collect(Collectors.toList());
        if (seeing.isEmpty()) return original.call(players, index);
        return seeing.get(index % seeing.size());
    }
}
