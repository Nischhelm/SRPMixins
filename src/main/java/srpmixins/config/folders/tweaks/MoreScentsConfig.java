package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import srpmixins.config.folders.TweaksConfig;

public class MoreScentsConfig {
    public static final String NAME = "Scents";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    public static final String CATEGORY_COMMENT = "SRP Scent configs for quick access and increase/decrease of scent lvl count\n" +
            "\n" +
            "--- A note about Scent behavior ---\n" +
            "Scents have four relevant states that modifies their behavior. This state changes over time:\n" +
            "- Scents start in Observer state, where they will make nearby (160x160x160 around the scent) parasites in darkness target their own target entity\n" +
            "- They turn Tactical after a few seconds, solely depending on phase dependent \"Scent Reaction Bonus\" property, measured in seconds (Msg: \"Scent is active\")\n" +
            "- When Tactical, once SRPSystems config \"Scent Wave Point\" seconds have elapsed, they turn to Aggressive\n" +
            "(Meaning both Observer and Tactical states are just waiting until their time comes)\n" +
            "- When Aggressive, if there are less than 6 parasites in an 160x160x160 area around them, they will turn to Builder state\n" +
            "- Builders then finally create Worms which spit out parasites taken from the \"Wave Spawn List\" depending on the scents level\n" +
            "\n" +
            "The scents level on the other hand depends on the phase it was created in and increases with parasites dying around it\n" +
            "Similar to phases the scent level uses an underlying point system with thresholds set in level dependent \"Points Required\" config\n" +
            "- Scents created by the death of parasites start with a point value using the phase dependent \"Scent Bonus\" (Msg: \"Scent was deployed\")\n" +
            "- While the starting level of Scents spawned by carcasses is fully dependent on the \"Lure Scent Level Desploy\" config value.\n" +
            "- When parasites nearby die and a new scent would have spawned, the existing one instead gets more points depending on the parasite types \"Scent Death Value\" set in base SRP config (Msg: \"Closest scent was notified\")";

    @Config.Comment({
            "Enable config overrides for Scent behavior.",
            "To have it all in one spot, or to modify the amount of scent levels (default: 0-8)",
            "When enabled and \"Scent Levels\" is empty on startup, SRPMixins will copy current SRP(System) configs into the lists.",
            "If you want to modify the \"Max Scent Level\" your best workflow is to enable this first, start the game, close it, then change max scent lvl and adapt the then filled lists."
    })
    @Config.Name(ENABLE_MORE_SCENTS)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableMoreScents = false;
    public static final String ENABLE_MORE_SCENTS = "Enable More Scents";

    @Config.Comment({
            "Number of scent levels to be used.",
            "If you modify this value, you will have to adapt \"Scent Levels\" to have \"Max Scent Level\" + 1 entries (so 9 with default 8 lvls), otherwise it will crash"
    })
    @Config.Name("Max Scent Level")
    @Config.RangeInt(min = 0)
    @Order(1)
    public byte maxScentLevel = 8;

    @Config.Comment("Settings for each scent level, the first entry is level 0. Needs \"Max Scent Level\" + 1 entries.")
    @Config.Name("Scent Levels")
    @Order(2)
    public List<ScentLevelSettings> levels = new ArrayList<>();

    @Config.Comment({
            "Wave spawn lists with scent level ranges and weights.",
            "Like the phases in \"More Phases\" spawn lists you can arbitrarily mix and match levels, so \"1\" works just as well as \"0-5, 8\"",
            "If the mob is from SRP, you can leave out the modid"
    })
    @Config.Name("Wave Spawn List")
    @Order(3)
    public List<WaveSpawnEntry> waveSpawnList = new ArrayList<>();

    @Config.Comment({
            "How many points a nearby scent is increased by when a dying parasite would have created a new scent, depending on parasite group or parasite",
            "Scent points are used to compare against the \"Points Required\" config to increase its level",
            "Pattern: group or name=value",
            "Examples: PURE=5, rupter=2, someaddonmodid:someaddonparaname=420",
            "If a parasite has a group and is named separately here, the parasite specific value will be used, the group value will be ignored"
    })
    @Config.Name("Mob Death Values")
    @Order(4)
    public LinkedHashMap<String, Integer> deathValues = new LinkedHashMap<>();

    public ScentLevelSettings get(int level) {
        return this.levels.get(level);
    }

    public static class ScentLevelSettings {
        @Config.Comment("Points required to reach this scent level. Scent level decides what mobs are spawned (see Wave Spawn List)")
        @Config.Name("Points Required")
        @Order(0)
        public int pointsRequired = 0;

        @Config.Comment("Min number of waves to spawn in Builder state")
        @Config.Name("Min Waves")
        @Order(1)
        public int minWaves = 0;

        @Config.Comment("Max number of waves to spawn in Builder state")
        @Config.Name("Max Waves")
        @Order(2)
        public int maxWaves = 0;

        @Config.Comment("Min number of mobs per wave")
        @Config.Name("Min Mobs per Wave")
        @Order(3)
        public int minMobs = 0;

        @Config.Comment("Max number of mobs per wave")
        @Config.Name("Max Mobs per Wave")
        @Order(4)
        public int maxMobs = 0;

        public ScentLevelSettings() {}

        public ScentLevelSettings(int pointsRequired, int minWaves, int maxWaves, int minMobs, int maxMobs) {
            this.pointsRequired = pointsRequired;
            this.minWaves = minWaves;
            this.maxWaves = maxWaves;
            this.minMobs = minMobs;
            this.maxMobs = maxMobs;
        }
    }

    public static class WaveSpawnEntry {
        @Config.Name("Scent Levels")
        @Order(0)
        public String levels = "";

        @Config.Name("Mob")
        @Order(1)
        public String mob = "";

        @Config.Name("Weight")
        @Order(2)
        public int weight = 1;

        public WaveSpawnEntry() {}

        public WaveSpawnEntry(String levels, String mob, int weight) {
            this.levels = levels;
            this.mob = mob;
            this.weight = weight;
        }
    }
}
