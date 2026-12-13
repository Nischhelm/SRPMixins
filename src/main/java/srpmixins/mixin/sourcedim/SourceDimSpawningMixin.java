package srpmixins.mixin.sourcedim;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.SRPSpawnPositions;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.sourcedim.SRPWorldProvider;

/**
 * Makes natural spawning in the source dimension pick floors near the player's height instead of random heights.
 * See {@link SRPSpawnPositions}.
 */
@SupportsLatestSRP
@Mixin(WorldEntitySpawner.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class SourceDimSpawningMixin {

    @WrapMethod(method = "getRandomChunkPosition")
    private static BlockPos srpmixins_sourceDimChunkSpawnPosition(World world, int x, int z, Operation<BlockPos> original) {
        if (SRPWorldProvider.isSourceDimension(world))
            return SRPSpawnPositions.getChunkSpawnPosition(world, x, z);
        return original.call(world, x, z);
    }

    @WrapOperation(
            method = "findChunksForSpawning",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos$MutableBlockPos;setPos(III)Lnet/minecraft/util/math/BlockPos$MutableBlockPos;")
    )
    private BlockPos.MutableBlockPos srpmixins_sourceDimPackOnFloor(
            BlockPos.MutableBlockPos pos, int x, int y, int z,
            Operation<BlockPos.MutableBlockPos> original,
            @Local(argsOnly = true) WorldServer world
    ) {
        if (SRPWorldProvider.isSourceDimension(world))
            y = SRPSpawnPositions.snapToFloor(world, x, y, z);
        return original.call(pos, x, y, z);
    }
}
