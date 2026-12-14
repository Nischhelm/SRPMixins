package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.config.folders.tweaks.PhasePointsConfig;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;

@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = false,
        name = ParaBiomeFixes.BIOME_SPREAD_PERFORMANCE_OVERHAUL,
        condition = MixinConfig.Condition.FALSE
)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = true,
        name = PhasePointsConfig.BIOME_SPREADING_PENALTY_FIRST_PHASE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class BiomeSpreadingPointsPhaseLock {

    @WrapOperation(
            method = {"spreadBiomeBlockStain", "spreadBiomeBlockTrunk"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z"),
            remap = false
    )
    private static boolean srpmixins_phaseLockBlock(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, Operation<Boolean> original) {
        int startPhase = ConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase;
        return SRPSaveDataCombined.forEachSide(data, id, side ->
                side.getEvolutionPhase(world.provider.getDimension()) >= startPhase
                && original.call(side, id, in, plus, world, canChangePhase));
    }
}