package srpmixins.util.customphasemechanics;

import srpmixins.compat.CompatUtil;
import srpmixins.config.SRPMixinsConfigHandler;

public class CustomPhaseModes {
    public static boolean playerPhases() {
        return SRPMixinsConfigHandler.playerphases.enabled;
    }

    //Chunk phases are incompatible with SRP Cotesia
    public static boolean chunkPhases() {
        return SRPMixinsConfigHandler.chunkphases.enabled && !CompatUtil.cotesia.isLoaded();
    }

    public static boolean chunkPhasesOnly() {
        return chunkPhases() && !playerPhases();
    }

    //Player phases with chunks raising the phase where the player is
    public static boolean combined() {
        return playerPhases() && chunkPhases();
    }
}
