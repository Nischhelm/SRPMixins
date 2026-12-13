package srpmixins.mixin.sourcedim;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.sourcedim.SRPWorldProvider;

/**
 * Strongholds in the source dimension get built whole, even where they hang in the caverns.
 * Vanilla only places their walls where there is no air and skips pieces that touch a liquid.
 */
@SupportsLatestSRP
@Mixin(StructureComponent.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class SolidStrongholdMixin {
    @ModifyVariable(method = "fillWithRandomizedBlocks", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean srpmixins_fillAir(boolean onlyReplaceNonAir, World world) {
        if (onlyReplaceNonAir && (Object) this instanceof StructureStrongholdPieces.Stronghold && SRPWorldProvider.isSourceDimension(world)) return false;
        return onlyReplaceNonAir;
    }

    @ModifyReturnValue(method = "isLiquidInStructureBoundingBox", at = @At("RETURN"))
    private boolean srpmixins_ignoreLiquids(boolean hasLiquid, World world, StructureBoundingBox box) {
        if (hasLiquid && (Object) this instanceof StructureStrongholdPieces.Stronghold && SRPWorldProvider.isSourceDimension(world)) return false;
        return hasLiquid;
    }
}
