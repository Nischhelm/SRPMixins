package srpmixins.util.customphasemechanics;

import srpmixins.compat.CompatUtil;
import srpmixins.config.SRPMixinsConfigHandler;

//Values from game start, the custom phase mixins only get applied based on those
public class CustomPhaseModes {
    private static final boolean PLAYER_PHASES = SRPMixinsConfigHandler.tweaks.phases.custom.usePlayerPhases;
    private static final boolean CHUNK_PHASES_CONFIG = SRPMixinsConfigHandler.tweaks.phases.custom.useChunkPhases;
    //Chunk phases are incompatible with SRP Cotesia
    private static final boolean CHUNK_PHASES = CHUNK_PHASES_CONFIG && !CompatUtil.cotesia.isLoaded();

    public static boolean playerPhases() {
        return PLAYER_PHASES;
    }

    public static boolean chunkPhasesConfig() {
        return CHUNK_PHASES_CONFIG;
    }

    public static boolean chunkPhases() {
        return CHUNK_PHASES;
    }

    public static boolean chunkPhasesOnly() {
        return chunkPhases() && !playerPhases();
    }

    //Player phases with chunks raising the phase where the player is
    public static boolean combined() {
        return playerPhases() && chunkPhases();
    }
}
