package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;

import java.util.LinkedHashMap;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class ParaBiomeTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.nodecolonyreset.json", () -> ConfigHandler.tweaks.parabiome.nodeColonyResetCheckFrequency > -1);
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.nodedistanceperdim.json", () -> !ConfigHandler.tweaks.parabiome.minNodeDistancePerDim.isEmpty());
    }

    @Config.Comment("Smooths client fog color and density updates and prevents unrelated world loads from clearing rendered fog.") //by landon and claude i don't understand shit about this but it works well enough now
    @Config.Name("Smooth Parasitic Biome Fog")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.smoothfog.json", defaultValue = true)
    @Order(0)
    public boolean smoothBiomeFog = true;

    @Config.Comment("SRP keeps a single fog density value for all players at the same time. " +
            "In Multiplayer this leads to desyncs with no fog appearing inside the biome, or fog appearing outside of the biome. " +
            "This makes the fog density per player instead.")
    @Config.Name("Per Player Parasitic Biome Fog")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.fogmultiplayerfix.json", defaultValue = true)
    @Order(1)
    public boolean fixBiomeFog = true;

    @Config.Comment("How often (in ticks) the server checks whether nodes/colonies have been removed (default: 24000). Set to -1 to disable the mixin.")
    @Config.Name("Node/Colony Removal Check Frequency")
    @Config.RangeInt(min = -1)
    @Order(2)
    public int nodeColonyResetCheckFrequency = 200;

    @Config.Comment({
            "Overrides SRP's \"Minimum Distance Between Nodes\" per dimension.",
            "Each entry is a dimension id with the minimum distance in blocks. Dimensions not listed use the SRP config value.",
            "Leaving this empty disables the mixin (needs restart)."
    })
    @Config.Name("Minimum Distance Between Nodes per dimension")
    @Order(3)
    public LinkedHashMap<Integer, Integer> minNodeDistancePerDim = new LinkedHashMap<>();
}
