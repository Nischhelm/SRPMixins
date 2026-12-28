package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.LinkedHashMap;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.util.SRPVersions;

public class ParaBiomeTweaks {
    public static final String NAME = "Parasite Biome";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Smooths client fog color and density updates and prevents unrelated world loads from clearing rendered fog.") //by landon and claude i don't understand shit about this but it works well enough now
    @Config.Name(SMOOTH_PARASITIC_BIOME_FOG)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean smoothBiomeFog = true;
    public static final String SMOOTH_PARASITIC_BIOME_FOG = "Smooth Parasitic Biome Fog";

    @Config.Comment("SRP keeps a single fog density value for all players at the same time. " +
            "In Multiplayer this leads to desyncs with no fog appearing inside the biome, or fog appearing outside of the biome. " +
            "This makes the fog density per player instead.")
    @Config.Name(PER_PLAYER_PARASITIC_BIOME_FOG)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixBiomeFog = true;
    public static final String PER_PLAYER_PARASITIC_BIOME_FOG = "Per Player Parasitic Biome Fog";

    @Config.Comment("How often (in ticks) the server checks whether nodes/colonies have been removed (default: 24000). Set to -1 to disable the mixin.")
    @Config.Name(NODE_COLONY_REMOVAL_CHECK_FREQUENCY)
    @Config.RangeInt(min = -1)
    @Order(2)
    public int nodeColonyResetCheckFrequency = 200;
    public static final String NODE_COLONY_REMOVAL_CHECK_FREQUENCY = "Node/Colony Removal Check Frequency";

    @Config.Comment({
            "Overrides SRP's \"Minimum Distance Between Nodes\" per dimension.",
            "Each entry is a dimension id with the minimum distance in blocks. Dimensions not listed use the SRP config value.",
            "Leaving this empty disables the mixin (needs restart)."
    })
    @Config.Name("Minimum Distance Between Nodes per dimension")
    @Order(3)
    public LinkedHashMap<Integer, Integer> minNodeDistancePerDim = new LinkedHashMap<>();
}
