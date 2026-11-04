package srpmixins.config.providers;

import srpmixins.SRPMixins;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChunkPhaseConfigProvider {
    public static final Map<String, Byte> biomeStartPhases = new HashMap<>();
    public static final List<Integer> chunkPhasesDimensionBlacklist = new ArrayList<>();

    //Deliberately copied/initialised here to stop ppl from changing it in game
    public static int chunkPhasesSpacing = SRPMixinsConfigHandler.tweaks.phases.custom.chunkSpacing;
    public static int chunkPhasesHalfSpacing = chunkPhasesSpacing >> 1; //Spacing divided by two and truncated (so it's different for odd vs even spacing)
    public static boolean chunkPhasesSpacingIsOdd = (chunkPhasesSpacing & 1) == 1;

    public static void reset(){
        biomeStartPhases.clear();
        chunkPhasesDimensionBlacklist.clear();

        init();
    }

    public static void init(){

        SRPMixinsConfigHandler.tweaks.phases.custom.biomeStartPhases.forEach((biomeId, startPhase) -> biomeStartPhases.put(biomeId.trim(), startPhase));

        for(int dimId : SRPMixinsConfigHandler.tweaks.phases.custom.dimensionBlacklist)
            chunkPhasesDimensionBlacklist.add(dimId);
    }
}
