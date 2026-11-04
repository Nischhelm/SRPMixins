package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.LinkedHashMap;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class CustomPhasesConfig {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.customphasesnoinfestationoverhaul.json", () -> !SRPMixinsConfigHandler.tweaks.infestation.infestationOverhaul && SRPMixinsConfigHandler.tweaks.phases.custom.isEnabled());
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.customphasesnobiomespreadoverhaul.json", () -> !SRPMixinsConfigHandler.fixes.parabiome.biomeSpreadOverhaul && SRPMixinsConfigHandler.tweaks.phases.custom.isEnabled());
    }

    @Config.Comment({
            "Do the evolution mechanic per player instead of per dimension, allowing better multiplayer.",
            "Can be combined with \"Use Chunk Phases\", see the description of this section."
    })
    @Config.Name("Use Player Phases")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.customphasemechanics.json", defaultValue = false)
    @Order(0)
    public boolean usePlayerPhases = false;

    @Config.Comment({
            "Do the evolution mechanic per chunk region instead of per dimension. World areas that are inhabited longer will have higher phases.",
            "Can be combined with \"Use Player Phases\", see the description of this section.",
            "Incompatible with SRP Cotesia, gets disabled if Cotesia is loaded."
    })
    @Config.Name("Use Chunk Phases")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.customphasemechanics.json", defaultValue = false)
    @Order(1)
    public boolean useChunkPhases = false;

    @Config.Comment("Worlds saved using player phases in SRPMixins 2.8.5 and earlier have their phase+point data accidentally spread out over multiple data files (one per dimension).\n" +
            "This patch loads old data and puts it into the global file in /data.\n" +
            "You can disable this patch to save a minimal amount of performance if you don't have worlds that were saved in SRPMixins 2.8.5 or older using player phases.\n" +
            "In an existing world it's enough to enter all dimensions once to have the patch be fully applied and allowing to disable this patch.")
    @Config.Name("Player Phases Legacy Patch")
    @Order(2)
    public boolean playerPhaseLegacyPatch = true;

    @Config.Comment("Allows to define dimension and targeted player name in all /srpevolution subcommands. Usage: /srpevolution xyz [optional:dimid] [optional:playername]")
    @Config.Name("Modify srpevolution Command")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.extendedevocommand.json", defaultValue = true)
    @Order(3)
    public boolean extendedEvoCommand = true;

    @Config.Comment({
            "Makes timers like evolution cooldown and min/max phase use the player specific playtime instead of the global worldtime.",
            "Enabling this will make players on servers stop losing cooldown etc while they are not online."
    })
    @Config.Name("Tick cooldowns individually")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.individualtick.json", defaultValue = true)
    @Order(4)
    public boolean individualTicks = true;

    @Config.Comment("If using chunk phases, a chunk region that gets points will be a square of this many chunks squared.\n" +
            "WARNING: never change this in an existing world, or you will lose your evolution progress")
    @Config.Name("Chunk Spacing")
    @Config.RequiresMcRestart
    @Config.RangeInt(min = 1)
    @Order(5)
    public int chunkSpacing = 3;

    @Config.Comment("If using chunk phases, how many regions around the current region should get updated when points or lure cooldown of a chunk change? It's a radius, so it will update a square of (2 x radius + 1)² regions. Default 3, so 7x7 regions")
    @Config.Name("Chunk Region Update Radius")
    @Config.RangeInt(min = 0)
    @Order(6)
    public int regionUpdateRadius = 2;

    @Config.Comment({
            "If using chunk phases, set the starting phase per biome id. All unset biomes will use the dimension default set in SRPSystems.cfg.",
            "Pattern: modid:biomename=startPhase"
    })
    @Config.Name("Chunk Biome Start Phases")
    @Order(7)
    public LinkedHashMap<String, Byte> biomeStartPhases = new LinkedHashMap<String, Byte>() {{
        put("minecraft:mutated_forest", (byte) -2);
    }};

    @Config.Comment("If using chunk phases, use regular dimension-wide phases for these dimensions to save performance")
    @Config.Name("Chunk Phases Dimension Blacklist")
    @Order(8)
    public int[] dimensionBlacklist = {
            -1,
            1,
            111
    };

    @Config.Comment("If using chunk phases, turn the dimension blacklist for chunk phases into a whitelist")
    @Config.Name("Chunk Phases Dimension Blacklist is Whitelist")
    @Order(9)
    public boolean dimensionBlacklistIsWhitelist = false;

    public boolean isEnabled() {
        return this.usePlayerPhases || this.useChunkPhases;
    }
}
