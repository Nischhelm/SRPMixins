package srpmixins.util.customphasemechanics;

import srpmixins.Tags;
import srpmixins.compat.CompatUtil;
import srpmixins.config.ConfigHandler;

//Values from game start, the custom phase mixins only get applied based on those
public class CustomPhaseModes {
    private static final boolean ENABLED = ConfigHandler.tweaks.phases.custom.isEnabled();
    private static final boolean PLAYER_PHASES = ConfigHandler.tweaks.phases.custom.usePlayerPhases && ENABLED;
    private static final boolean CHUNK_PHASES_CONFIG = ConfigHandler.tweaks.phases.custom.useChunkPhases && ENABLED;
    //Chunk phases are incompatible with SRP Cotesia
    private static final boolean CHUNK_PHASES = CHUNK_PHASES_CONFIG && !CompatUtil.cotesia.isLoaded();

    static {
        if (!ENABLED && (ConfigHandler.tweaks.phases.custom.usePlayerPhases || ConfigHandler.tweaks.phases.custom.useChunkPhases))
            Tags.LOGGER.warn("SRPMixins: Player and Chunk Phases need SRP 1.9.21 or 1.10.9+ and got disabled");
    }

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
