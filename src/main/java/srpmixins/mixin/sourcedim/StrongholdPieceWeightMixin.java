package srpmixins.mixin.sourcedim;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.gen.structure.StructureStrongholdPieces;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.sourcedim.ruins.ParasiteStrongholdGen;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.sourcedim.ruins.StrongholdPieceWeight;

@SupportsLatestSRP
@Mixin(targets = "net.minecraft.world.gen.structure.StructureStrongholdPieces$PieceWeight")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public abstract class StrongholdPieceWeightMixin implements StrongholdPieceWeight {
    @Shadow public Class<? extends StructureStrongholdPieces.Stronghold> pieceClass;
    @Shadow @Final @Mutable public int pieceWeight;
    @Shadow public int instancesLimit;

    @Unique private int srpmixins$vanillaWeight = -1;
    @Unique private int srpmixins$vanillaLimit;

    @Override
    public void srpmixins$setMoreStairs(boolean moreStairs) {
        if (this.pieceClass != StructureStrongholdPieces.Stairs.class && this.pieceClass != StructureStrongholdPieces.StairsStraight.class) return;
        if (this.srpmixins$vanillaWeight == -1) {
            this.srpmixins$vanillaWeight = this.pieceWeight;
            this.srpmixins$vanillaLimit = this.instancesLimit;
        }
        this.pieceWeight = moreStairs ? ParasiteStrongholdGen.STAIRS_WEIGHT : this.srpmixins$vanillaWeight;
        this.instancesLimit = moreStairs ? ParasiteStrongholdGen.STAIRS_LIMIT : this.srpmixins$vanillaLimit;
    }
}
