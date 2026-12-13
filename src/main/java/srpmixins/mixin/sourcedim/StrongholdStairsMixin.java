package srpmixins.mixin.sourcedim;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.ruins.ParasiteStrongholdGen;
import srpmixins.sourcedim.ruins.StrongholdPieceWeight;

import java.util.List;
import srpmixins.util.SupportsLatestSRP;

/** Strongholds in the source dimension get a lot more stairs, so they reach further down. */
@SupportsLatestSRP
@Mixin(StructureStrongholdPieces.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class StrongholdStairsMixin {
    @Shadow private static List<?> structurePieceList; //PieceWeight is package-private..

    @Inject(method = "prepareStructurePieces", at = @At("TAIL"))
    private static void srpmixins_moreStairs(CallbackInfo ci) {
        boolean moreStairs = ParasiteStrongholdGen.isBuilding();
        for (Object weight : structurePieceList) ((StrongholdPieceWeight) weight).srpmixins$setMoreStairs(moreStairs);
    }
}
