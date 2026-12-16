package srpmixins.mixin.modcompat.overlast.customphases.full.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.overlast.crafttweaker.TweakManager;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.player.IPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.CustomPhaseContext;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//Sets the player for the OverUtil calls of OverLast's CraftTweaker methods
@SRPVersions(since = "1.10.0")
@Mixin(TweakManager.class)
public abstract class TweakManagerMixin {
    @WrapMethod(method = "getEvolutionPhase", remap = false)
    private static int srpmixins_setContextPlayer_getEvolutionPhase(IPlayer player, Operation<Integer> original){
        return CustomPhaseContext.forPlayer(CraftTweakerMC.getPlayer(player), () -> original.call(player));
    }

    @WrapMethod(method = "setEvolutionPhase", remap = false)
    private static void srpmixins_setContextPlayer_setEvolutionPhase(IPlayer player, byte phase, Operation<Void> original){
        CustomPhaseContext.forPlayer(CraftTweakerMC.getPlayer(player), () -> original.call(player, phase));
    }

    @WrapMethod(method = "getCooldown", remap = false)
    private static int srpmixins_setContextPlayer_getCooldown(IPlayer player, Operation<Integer> original){
        return CustomPhaseContext.forPlayer(CraftTweakerMC.getPlayer(player), () -> original.call(player));
    }

    @WrapMethod(method = "setCooldown", remap = false)
    private static void srpmixins_setContextPlayer_setCooldown(IPlayer player, int cooldown, Operation<Void> original){
        CustomPhaseContext.forPlayer(CraftTweakerMC.getPlayer(player), () -> original.call(player, cooldown));
    }

    @WrapMethod(method = "getEvoPoint", remap = false)
    private static int srpmixins_setContextPlayer_getEvoPoint(IPlayer player, Operation<Integer> original){
        return CustomPhaseContext.forPlayer(CraftTweakerMC.getPlayer(player), () -> original.call(player));
    }

    @WrapMethod(method = "addEvoPoint", remap = false)
    private static void srpmixins_setContextPlayer_addEvoPoint(IPlayer player, int points, Operation<Void> original){
        CustomPhaseContext.forPlayer(CraftTweakerMC.getPlayer(player), () -> original.call(player, points));
    }
}
