package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;

@Mixin(ParasiteEventWorld.class)
public abstract class BiomeSpreadingPointsPhaseLock {

    @WrapOperation(
            method = {"spreadBiomeBlockStain", "spreadBiomeBlockTrunk"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z"),
            remap = false
    )
    private static boolean srpmixins_phaseLockBlock(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, Operation<Boolean> original) {
        int startPhase = SRPMixinsConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase;
        return SRPSaveDataCombined.forEachSide(data, id, side ->
                side.getEvolutionPhase(world.provider.getDimension()) >= startPhase
                && original.call(side, id, in, plus, world, canChangePhase));
    }
}