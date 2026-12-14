package srpmixins.mixin.phasepointfixes.lures;

import com.dhanantry.scapeandrunparasites.block.BlockEvolutionLure;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigProvider;
import srpmixins.config.folders.tweaks.LureTweaks;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;

@Mixin(BlockEvolutionLure.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = LureTweaks.DIR, defaultEnabled = false,
        name = LureTweaks.CARCASS_PHASE_DEPENDENT
)
public abstract class CarcassValuePerPhase {
    @WrapOperation(
            method = "onBlockActivated",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z", remap = false)
    )
    private boolean srpmixins_lurePhaseMultiplier(SRPSaveData data, int dimId, int points, boolean isAdding, World world, boolean canChangePhase, Operation<Boolean> original) {
        int multi = ConfigProvider.getLurePhaseMultiplier(SRPSaveDataCombined.playerSide(data).getEvolutionPhase(dimId));
        return SRPSaveDataCombined.forEachSide(data, dimId, side -> original.call(side, dimId, points * multi, isAdding, world, canChangePhase));
    }
}