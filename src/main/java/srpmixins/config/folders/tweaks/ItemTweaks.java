package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class ItemTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.blockbreakblacklist.json", () -> !SRPMixinsConfigHandler.tweaks.items.blockBreakBlacklist.isEmpty());
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.foodstealblacklist.json", () -> !SRPMixinsConfigHandler.tweaks.items.foodBlacklist.isEmpty());
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.nodecompassfix.json", () -> SRPMixinsConfigHandler.tweaks.items.nodeCompassMaxDist.length != 0);
    }

    @Config.Comment("Max distance to a node of stage 1,2,3 to be found by the node compass. Will be disabled if its not exactly three entries. Clear the list if you want to disable it.")
    @Config.Name("Node Compass max distance")
    @Order(0)
    public int[] nodeCompassMaxDist = {
            Integer.MAX_VALUE,
            Integer.MAX_VALUE,
            Integer.MAX_VALUE
    };

    @Config.Comment({
            "Parasites regularly break blocks. Use this list to blacklist some blocks for certain parasites or parasite groups.",
            "Special group names: PRIMITIVE, ADAPTED, PURE, PREEMINENT, ANCIENT, NEXUS, DETERRENT, ASSIMILATED, FERAL, INBORN, HIJACKED, CRUDE",
            "For specific parasites use their ingame mobid so for example ada_longarms",
            "Each entry is a block (modid:blockname, or modid:blockname:metadata for only that metadata 0-15) with a list of parasite mobids and parasite groups"
    })
    @Config.Name("Block Break Blacklist")
    @Order(1)
    public LinkedHashMap<String, ArrayList<String>> blockBreakBlacklist = new LinkedHashMap<>();

    @Config.Comment({
            "Adaptable mobs can steal food from the players inventory via attacks or scary orbs. Use this blacklist to disable them from stealing certain foods.",
            "Pattern: modid:itemname=metadata, use -1 as metadata for any metadata"
    })
    @Config.Name("Food Steal Item Blacklist")
    @Order(2)
    public LinkedHashMap<String, Integer> foodBlacklist = new LinkedHashMap<>();

    @Config.Comment("Set to true to make the food steal item blacklist a whitelist instead")
    @Config.Name("Food Steal Item Blacklist is Whitelist")
    @Order(3)
    public boolean foodBlacklistIsWhitelist = false;

    @Config.Comment("Replaces all SRP loot configs with vanilla loot table jsons that will be written into /config/srpmixins/loot_tables/some_parasite.json and can be modified there.\n" +
            "Delete files there to make them regenerate from SRPs config system.\n" +
            "For people wanting to add looting modifiers to SRP drops, the relevant LootingEnchantBonus/RandomChanceWithLooting modifiers are already setup with default values of \"no looting effect\"" +
            "You can optionally use the loot condition srp_phase (member: \"phase_range\" (value: min & max or just an integer)) to vary the loot tables over evolution phase")
    @Config.Name("Use Vanilla Loot Tables")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.loottables.json", defaultValue = false)
    @Order(4)
    public boolean useLootTables = false;
}
