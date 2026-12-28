package srpmixins.mixin.colonyfloorloopfix;

import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.util.SRPVersions;

/**
 * Colony buildings fill their floors by walking north/east/west from the center until they hit an SRP block, which is
 * supposed to be the building's own wall. If the wall has a gap (something was in the way when it got built), the
 * walk never ends and keeps generating new chunks forever, freezing the server.
 * Anything further than {@link #srpmixins$MAX_FLOOR_DISTANCE} blocks from the center now counts as a wall.
 */
// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.11")
@Mixin(WorldGenParasiteColonyBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = true,
        name = ParaBiomeFixes.FIX_COLONY_BUILDING_ENDLESS_FLOOR
)
public abstract class ColonyFloorLoopFix {
    @Unique private static final int srpmixins$MAX_FLOOR_DISTANCE = 14;

    @WrapOperation(
            method = "addFloor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;", remap = true),
            remap = false
    )
    private IBlockState srpmixins_stopAtMaxDistance(World world, BlockPos pos, Operation<IBlockState> original, @Local(argsOnly = true) BlockPos center) {
        if (Math.abs(pos.getX() - center.getX()) > srpmixins$MAX_FLOOR_DISTANCE || Math.abs(pos.getZ() - center.getZ()) > srpmixins$MAX_FLOOR_DISTANCE)
            return SRPBlocks.ParasiteRubbleDense.getDefaultState();
        return original.call(world, pos);
    }
}
