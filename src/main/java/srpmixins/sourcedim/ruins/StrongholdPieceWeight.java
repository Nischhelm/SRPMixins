package srpmixins.sourcedim.ruins;

/** Implemented by vanilla's stronghold piece weights, see StrongholdPieceWeightMixin. */
public interface StrongholdPieceWeight {
    /** Switches the stair pieces between vanilla's weight and limit and the ones for the source dimension. */
    void srpmixins$setMoreStairs(boolean moreStairs);
}
