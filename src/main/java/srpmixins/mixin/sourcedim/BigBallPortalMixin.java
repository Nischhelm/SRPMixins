package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.portal.SourcePortals;
import srpmixins.util.SupportsLatestSRP;

import java.util.Random;

/**
 * Turns every Big Ball into a portal between overworld and source dimension once it's generated.
 * See {@link SourcePortals#makePortalBall}.
 */
@SupportsLatestSRP
@Mixin(WorldGenParasiteBigBall.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class BigBallPortalMixin {
    /** Where the ball structure got placed during the current generate call (before the -6 x/z offset). */
    @Unique private BlockPos srpmixins$ballPos = null;

    @ModifyArg(
            method = "generate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/gen/WorldGenCustomStructures;generateInPosition(Lcom/dhanantry/scapeandrunparasites/world/gen/structure/WorldGenStructure;Ljava/util/Random;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V", remap = false),
            index = 3
    )
    private BlockPos srpmixins_rememberBallPos(BlockPos pos) {
        this.srpmixins$ballPos = pos;
        return pos;
    }

    //SRP 1.10+ passes two more offsets
    @ModifyArg(
            method = "generate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/gen/WorldGenCustomStructures;generateInPosition(Lcom/dhanantry/scapeandrunparasites/world/gen/structure/WorldGenStructure;Ljava/util/Random;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;III)V", remap = false),
            index = 3
    )
    private BlockPos srpmixins_rememberBallPosLatest(BlockPos pos) {
        return this.srpmixins_rememberBallPos(pos);
    }

    @ModifyReturnValue(
            method = "generate",
            at = @At("RETURN")
    )
    private boolean srpmixins_makePortalBall(boolean generated, World world, Random rand, BlockPos position) {
        BlockPos ballPos = this.srpmixins$ballPos;
        this.srpmixins$ballPos = null;
        //generateInPosition places the structure 6 blocks towards -x/-z
        if (generated && ballPos != null) SourcePortals.makePortalBall(world, ballPos.add(-6, 0, -6));
        return generated;
    }
}
