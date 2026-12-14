package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import srpmixins.config.folders.TweaksConfig;

public class ItemTweaks {
    public static final String NAME = "Items and Blocks";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Max distance to a node of stage 1,2,3 to be found by the node compass. Will be disabled if its not exactly three entries. Clear the list if you want to disable it.")
    @Config.Name(NODE_COMPASS_MAX_DISTANCE)
    @Order(0)
    public int[] nodeCompassMaxDist = {
            Integer.MAX_VALUE,
            Integer.MAX_VALUE,
            Integer.MAX_VALUE
    };
    public static final String NODE_COMPASS_MAX_DISTANCE = "Node Compass max distance";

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
    @Config.Name(USE_VANILLA_LOOT_TABLES)
    @Config.RequiresMcRestart
    @Order(4)
    public boolean useLootTables = false;
    public static final String USE_VANILLA_LOOT_TABLES = "Use Vanilla Loot Tables";
}
