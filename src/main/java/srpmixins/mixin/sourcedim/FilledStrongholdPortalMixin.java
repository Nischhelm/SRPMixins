package srpmixins.mixin.sourcedim;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.sourcedim.SRPWorldProvider;

/** End portal frames of strongholds in the source dimension always have all their eyes, so the portal is open. */
@SupportsLatestSRP
@Mixin(StructureStrongholdPieces.PortalRoom.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class FilledStrongholdPortalMixin {
    @ModifyExpressionValue(method = "addComponentParts", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F"))
    private float srpmixins_alwaysFilled(float original, @Local(argsOnly = true) World world) {
        return SRPWorldProvider.isSourceDimension(world) ? 1.0F : original;
    }
}
