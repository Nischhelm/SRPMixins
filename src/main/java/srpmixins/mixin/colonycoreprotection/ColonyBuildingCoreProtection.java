package srpmixins.mixin.colonycoreprotection;

import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBase;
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

/** The colony buildings themselves don't overwrite node/colony cores or source portals either. */
// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(WorldGenParasiteColonyBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = true,
        name = ParaBiomeFixes.FIX_COLONY_BUILDINGS_REPLACING_CORES
)
public abstract class ColonyBuildingCoreProtection {
    @WrapOperation(
            method = {"placeBlock", "placeReplacement", "placeVine"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/gen/feature/WorldGenParasiteColonyBase;setBlockAndNotifyAdequately(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V", remap = true),
            remap = false
    )
    private void srpmixins_keepCores(WorldGenParasiteColonyBase instance, World world, BlockPos pos, IBlockState state, Operation<Void> original) {
        if (ColonyCoreProtection.isProtected(world, pos)) return;
        original.call(instance, world, pos, state);
    }
}
