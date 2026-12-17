package srpmixins.mixin.colonycoreprotection;

import com.dhanantry.scapeandrunparasites.block.BlockColonyStructure;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.util.ColonyCoreProtection;
import srpmixins.util.SRPVersions;

/**
 * Colony buildings stand on pillars of flesh that grow up from colony structure blocks. Each pillar block clears the
 * soft blocks around it and turns its own spot into flesh, without checking for node/colony cores, so colonies
 * could overwrite their own core. Cores and source portals are skipped now.
 */
// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(BlockColonyStructure.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = true,
        name = ParaBiomeFixes.FIX_COLONY_BUILDINGS_REPLACING_CORES
)
public abstract class ColonyPillarCoreProtection {
    @WrapOperation(
            method = "placePillarBlock",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Z", remap = true),
            remap = false
    )
    private boolean srpmixins_keepCores(World world, BlockPos pos, IBlockState state, Operation<Boolean> original) {
        if (ColonyCoreProtection.isProtected(world, pos)) return false;
        return original.call(world, pos, state);
    }
}
