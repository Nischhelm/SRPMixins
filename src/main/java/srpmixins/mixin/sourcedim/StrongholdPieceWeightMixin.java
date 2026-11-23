package srpmixins.mixin.sourcedim;

import net.minecraft.world.gen.structure.StructureStrongholdPieces;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import srpmixins.sourcedim.ruins.ParasiteStrongholdGen;
import srpmixins.sourcedim.ruins.StrongholdPieceWeight;

@Mixin(targets = "net.minecraft.world.gen.structure.StructureStrongholdPieces$PieceWeight")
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
