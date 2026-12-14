package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import srpmixins.config.folders.TweaksConfig;

public class SpawningTweaks {
    public static final String NAME = "Spawning";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment({
            "Blacklist of biomes and dimensions in which no parasites will spawn.",
            "This works only for phases on + custom spawner on, except if \"Fix Spawning Entirely\" is enabled, in which case it always works.",
            "Each entry is a dimension id with a list of biomes (modid:biomename) or full mods (modid).",
            "Use an empty list to disable the full dimension."
    })
    @Config.Name("Parasite Spawning Biome Blacklist per dimension")
    @Order(0)
    public LinkedHashMap<Integer, ArrayList<String>> biomeBlacklist = new LinkedHashMap<>();

    @Config.Comment("Use Biome Blacklist as Whitelist")
    @Config.Name("Parasite Spawning Biome Blacklist per dimension is whitelist")
    @Order(1)
    public boolean biomeBlacklistIsWhitelist = false;

    @Config.Comment({
            "Max evolution phase at which the \"Parasite Spawning Biome Blacklist per dimension\" is active.",
            "Above this phase, the black-/whitelist is ignored, including fully disabled dimensions."
    })
    @Config.Name("Parasite Spawning Biome Blacklist - Max Phase")
    @Config.RangeInt(min = -2)
    @Order(2)
    public int biomeBlacklistMaxPhase = 8;

    @Config.Comment({
            "SRP does summoning via a max point system. Both don't really work and especially don't get saved/read to NBT so just unloading/reloading a parasite will clear its summon list. This does it correctly.",
            "Pattern: paraname=maxSummonPoints",
            "Set to -1 to ignore points.",
            "Clear the list to disable this overhaul (requires restart)."
    })
    @Config.Name("Summoning Overhaul - Max Summon Points")
    @Order(3)
    public LinkedHashMap<String, Integer> summoningOverhaul = new LinkedHashMap<String, Integer>() {{
        put("pri_summoner", 4);
        put("ada_summoner", 6);
        put("beckon_si", 4);
        put("beckon_sii", 9);
        put("beckon_siii", 12);
        put("beckon_siv", 12);
        put("dispatcher_si", 3);
        put("dispatcher_sii", 5);
        put("dispatcher_siii", 7);
        put("dispatcher_siv", 9);
        put("bomber_light", 3);
        put("grunt", 3);
        put("monarch", 3);
        put("overseer", 6);
        put("vigilante", 3);
        put("warden", 3);
        put("marauder", 3);
        put("bomber_heavy", 3);
        put("wraith", 3);
        put("bogle", 3);
        put("haunter", 3);
        put("carrier_colony", 3);
        put("architect", 6);
    }};

    @Config.Comment("Auto fill the conversion rules with existing conversion pathways when they happen. Will be updated on logout.")
    @Config.Name("Conversion Phase Lock Rules - Auto fill")
    @Order(4)
    public boolean autoFillConversionRules = false;

    @Config.Comment({
            "A lot of parasites evolve into each other. Use this list to stop specific evolution pathways until a specific phase is reached.",
            "Note: this also works for COTH conversions (assim/feral/hijack/incomplete forms), use modid:mobname in that case. For SRP mobs you don't need to note the modid.",
            "Special case: for incomplete forms use incompleteform without _small or _medium."
    })
    @Config.Name(CONVERSION_PHASE_LOCK_RULES)
    @Order(5)
    public List<ConversionRule> conversionRules = new ArrayList<>();
    public static final String CONVERSION_PHASE_LOCK_RULES = "Conversion Phase Lock Rules";

    public static class ConversionRule {
        @Config.Name("Parasite In")
        @Order(0)
        public String mobIn = "";

        @Config.Name("Parasite Out")
        @Order(1)
        public String mobOut = "";

        @Config.Name("Min Phase")
        @Order(2)
        public int minPhase = 0;

        public ConversionRule() {}

        public ConversionRule(String mobIn, String mobOut, int minPhase) {
            this.mobIn = mobIn;
            this.mobOut = mobOut;
            this.minPhase = minPhase;
        }
    }

    @Config.Comment("In situations where parasite spawns should ignore light levels, they are still prevented by blocklight (torches and other light sources).\n" +
            "These situations are:\n" +
            "\t- when the phase is above the \"Phase Parasites Ignore Sunlight\"\n" +
            "\t- when inside a parasite biome\n" +
            "\t- or if \"Mobs Ignore Sun\" option is true (and evo phases off)\n" +
            "This config varies that behavior:\n" +
            "--- Parasites will only spawn if the blocklight is lower or equal to the given value. ---\n" +
            "Examples: Set to 16 to make light sources not affect spawning at all.\n" +
            "Or set to 0 to prevent any spawning if there is any blocklight on a block.\n" +
            "Default value of 7 is how SRP handles it.\n" +
            "NOTE: this config replaces the old RLMixins \"Parasite Light Level (SRParasites)\" mixin toggle (enabled = set to 16)")
    @Config.Name(MIN_BLOCKLIGHT_THRESHOLD)
    @Config.RequiresMcRestart
    @Config.RangeInt(min = 0, max = 16)
    @Order(6)
    public int blockLightThresholdTwo = 7;
    public static final String MIN_BLOCKLIGHT_THRESHOLD = "Min Blocklight Threshold";

    @Config.Comment("Add rules to disable parasite variants. You can specify:\n" +
            "\t- group: mob group (INBORN, PRIMITIVE, ADAPTED, PURE, PREEMINENT)\n" +
            "\t- mob: specific mob or spacebar-separated list of mobs\n" +
            "\t- dim: dimension id\n" +
            "\t- phase: minphase and/or maxphase using operations >,<,=,!=,<=,>=\n" +
            "\t- nodes: count of nodes in the dimension, using the same operations\n" +
            "\t- variant: VIRULENT (green), BERSERKER (red), BREACHER (purple/dark) or SPECIAL (see below), can be multiple spacebar-separated ones" +
            "In situations where a rule is applicable, the named variant will be disabled.\n" +
            "Example: To disable all breacher parasites until phase 5 you do \"[phase <= 5] [variant = BREACHER]\"\n" +
            "Available variants:\n" +
            "Parasites that have VIRULENT, BERSERKER and BREACHER variants: ada_arachnida, ada_bolster, ada_longarms, ada_reeker, ada_summoner, pri_arachnida, pri_longarms, pri_reeker, pri_summoner, grunt\n" +
            "Parasites that have a BREACHER variant but no VIRULENT/BERSERKER: ada_manducater, ada_yelloweye, pri_devourer, pri_manducater, pri_yelloweye, all pures except grunt (light_bomber, marauder, monarch, overseer, vigilante, warden)\n" +
            "Rupters and Manglers only have VIRULENT and BERSERKER variants, but no BREACHER.\n" +
            "Primitive Bolsters only have VIRULENT and BREACHER variants, but no BERSERKER\n" +
            "SPECIAL cases: \n" +
            "\t- Variants with changed stats: ada_longarms (tyrant), carrier_colony (armored), haunter (armored), pri_reeker (pale), monarch (deviantive), thrall (unnamed, no skin change)\n" +
            "\t- All three carriers (light_carrier, heavy_carrier, flying_carrier) have empty variant\n" +
            "\t- sim_enderman has crawling variant"
    )
    @Config.Name("Variant Disable Rules")
    @Order(7)
    public List<String> variantDisableRules = new ArrayList<>();

    @Config.Comment("Despawn timer rules in ticks. Rules can be defined per phase, dimension, parasite and parasite group.\n" +
            "Format: [dim = xxx] [phase><= xxx] [mob = x y z] [group = xxx] despawnTimer\n" +
            "Where all [] entries are optional and are handled with an AND connection if multiple are present.\n" +
            "For phase the operator options are =, !=, <, >, <= and >= \n" +
            "To define a specific area of phases, you can also use the \"phase\" keyword twice\n" +
            "\"mob\" can list multiple whitespace separated parasite names (without srparasites:), group can only name one\n" +
            "All rules that fit to the current state will be applied and add up to the total despawn timer.\n" +
            "If phases are disabled, rules using phases will be ignored.\n" +
            "These rules will only apply to parasites that would otherwise not despawn (depending on SRP config/default behavior). Parasites that would despawn anyway will not be affected.\n" +
            "Rules will usually apply on parasite creation so a given phase rule will mean the phase the entity got created in.\n" +
            "If the total timer is 0 or lower it won't apply.")
    @Config.Name(DESPAWN_TIMER_RULES)
    @Order(8)
    public List<String> despawnTimerRules = new ArrayList<>(Arrays.asList(
            "[group = ASSIMILATED] 24000",              //20 minutes for assimilated
            "[mob = sim_bigspider] -12000",             //10 minutes for big spider instead
            "[group = CRUDE] 48000"                    //40 minutes for incomplete forms and moving flesh
    ));
    public static final String DESPAWN_TIMER_RULES = "Despawn Timer Rules";

    @Config.Comment("Make Assimilated+Feral Endermen be able to despawn if they got converted in the end (performance)")
    @Config.Name(END_SIMMERMEN_DESPAWN)
    @Config.RequiresMcRestart
    @Order(9)
    public boolean despawnEndSimmermen = true;
    public static final String END_SIMMERMEN_DESPAWN = "End Simmermen despawn";

    @Config.Comment("Parasite mob cap tweaks")
    @Config.Name(MobCapTweaks.NAME)
    @Order(10)
    public MobCapTweaks mobCaps = new MobCapTweaks();
}
