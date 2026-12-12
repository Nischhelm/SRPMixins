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
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.tweaks.LureTweaks;
import srpmixins.util.OperationUtil;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;

@SupportsLatestSRP
@Mixin(value = BlockEvolutionLure.class, priority = 100)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = LureTweaks.DIR, defaultEnabled = false,
        name = LureTweaks.CARCASSES_DECREASE_MAX_ONE_PHASE
)
public class DecreaseMaxOnePhase {
    @WrapOperation(
            method = "onBlockActivated",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z", remap = false)
    )
    private boolean srpmixins_onlyDecreaseByOne(
            SRPSaveData instance,
            int id, int addedPoints, boolean plus, World worldIn, boolean canChangePhase,
            Operation<Boolean> original
    ) {
        return SRPSaveDataCombined.forEachSide(instance, id, side -> {
            byte evoPhase = side.getEvolutionPhase(worldIn.provider.getDimension());
            int cappedPoints = addedPoints;
            //cap addedPoints with max the distance to lowest points of next lower phase (phase5 99% --> phase4 0%)
            if(evoPhase > 1) cappedPoints = Math.max(addedPoints, SRPConfigProvider.getPhaseMinPoints((byte)(evoPhase-1)) - side.getTotalKills(worldIn.provider.getDimension()));
            return original.call(side, id, cappedPoints, plus, worldIn, canChangePhase);
        });
    }

    @WrapOperation(
            method = "onBlockActivated",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZI)Z", remap = false)
    )
    private boolean srpmixins_onlyDecreaseByOneLatest(
            SRPSaveData instance,
            int id, int addedPoints, boolean plus, World worldIn, boolean canChangePhase, int srcID,
            Operation<Boolean> original
    ) {
        return srpmixins_onlyDecreaseByOne(instance, id, addedPoints, plus, worldIn, canChangePhase, OperationUtil.appendArgs(original, srcID));
    }
}
