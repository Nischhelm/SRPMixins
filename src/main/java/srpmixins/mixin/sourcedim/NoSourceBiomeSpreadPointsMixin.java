package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.util.OperationUtil;
import srpmixins.util.SupportsLatestSRP;

/** No phase points from the parasite biome spreading in the source dimension. The biome spread overhaul handles this itself. */
//@Pseudo as BlockParasiteSpreading only exists in SRP 1.10+
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld",
        "com.dhanantry.scapeandrunparasites.block.BlockParasiteSpreading"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class NoSourceBiomeSpreadPointsMixin {

    @WrapOperation(
            method = {"spreadBiomeBlockStain", "spreadBiomeBlockTrunk"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;Z)Z"),
            remap = false
    )
    private static boolean srpmixins_noSourceSpreadPoints(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, Operation<Boolean> original) {
        if (SRPWorldProvider.isSourceDimension(world)) return false;
        return original.call(data, id, in, plus, world, canChangePhase);
    }

    @WrapOperation(
            method = {"spreadBiomeBlockStain", "spreadBiomeBlockTrunk"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZI)Z"),
            remap = false
    )
    private static boolean srpmixins_noSourceSpreadPointsLatest(SRPSaveData data, int id, int in, boolean plus, World world, boolean canChangePhase, int srcId, Operation<Boolean> original) {
        return srpmixins_noSourceSpreadPoints(data, id, in, plus, world, canChangePhase, OperationUtil.appendArgs(original, srcId));
    }
}
