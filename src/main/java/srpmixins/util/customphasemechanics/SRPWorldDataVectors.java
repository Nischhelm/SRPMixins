package srpmixins.util.customphasemechanics;

import net.minecraft.util.math.BlockPos;

//Vectors (EIVs) of SRP 1.10+, which SRPMixins can't compile against
public interface SRPWorldDataVectors {
    int srpmixins$getVectorCount();
    BlockPos srpmixins$getVectorPos(int idx);
    int srpmixins$getVectorHealth(int idx);
}
