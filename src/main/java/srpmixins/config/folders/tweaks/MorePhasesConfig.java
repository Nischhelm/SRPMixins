package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.util.SRPVersions;

import java.util.ArrayList;
import java.util.List;

public class MorePhasesConfig {
    public static final String NAME = "More Phases";
    public static final String DIR = PhaseTweaks.DIR + "." + NAME;

    public static final String SRP_DEFAULT = "default";
    public static final String SRP_VALUE_COMMENT = "Negative: use SRP's value of this phase (of phase 10 for phases above 10)";

    @Config.Comment({
            "SRP uses a fixed max phase of 10. Increase or decrease it with \"Max Phase\".",
            "Using this will disable the base SRP configs for the values that are listed here.",
            "When enabled and \"Phases\" is empty on startup, SRPMixins copies the current SRP config values into \"Phases\" and \"Phase Spawn List\".",
            "If you want to modify the \"Max Phase\" your best workflow is to enable this first, start the game, close it, then change max phase and adapt the then filled lists."
    })
    @Config.Name(ENABLE_MORE_PHASES)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableMorePhases = false;
    public static final String ENABLE_MORE_PHASES = "Enable More Phases";

    @Config.Comment("SRP uses a fixed max phase of 10. Increase or decrease it with this value.")
    @Config.Name("Max Phase")
    @Order(1)
    public byte maxEvolutionPhase = 10;

    @Config.Comment({
            "Settings for each phase, the first entry is phase 0. Needs \"Max Phase\" + 1 entries.",
            "Clear this list if you want SRPMixins to re-copy over your SRP config values."
    })
    @Config.Name("Phases")
    @Order(2)
    public List<PhaseSettings> phases = new ArrayList<>();

    @Config.Comment({
            "Parasites that will spawn at each phase.",
            "Phases pattern: startPhase - endPhase, otherPhase, anotherPhase, etc. For example \"0 - 2, 5\""
    })
    @Config.Name("Phase Spawn List")
    @Order(3)
    public List<PhaseSpawnEntry> phaseSpawnList = new ArrayList<>();

    public PhaseSettings get(int phase) {
        return this.phases.get(phase);
    }

    public static class PhaseSettings {
        @Config.Comment("Number of points required to reach this phase")
        @Config.Name("Points")
        @Order(0)
        public int points = 0;

        @Config.Comment("Each second the killcount of each parasite will go up by this amount")
        @Config.Name("Killcount Plus")
        @Order(1)
        public double killCountPlus = 0;

        @Config.Comment("Message sent to all players in the current world when parasites reach this phase")
        @Config.Name("Warning Message")
        @Order(2)
        public String warning = "";

        @Config.Comment("Parasites will not be able to earn points until this time (seconds) has passed after the phase has started, working like a lure cooldown")
        @Config.Name("Delay")
        @Order(3)
        public int delay = 0;

        @Config.Comment("Number of points gained when skipping the night")
        @Config.Name("Sleep Penalty")
        @Order(4)
        public int sleepPenalty = 0;

        @Config.Comment("Only used if Custom Phase Spawner is disabled, otherwise the spawn list is used. If a parasite type ID is less than or equal to this number, the parasite will not spawn")
        @Config.Name("Minimum Parasite Type ID")
        @Order(5)
        public int minParasiteId = 0;

        @Config.Comment("Only used if Custom Phase Spawner is disabled, otherwise the spawn list is used. If a parasite type ID is equal to or greater than this number, the parasite will not spawn")
        @Config.Name("Maximum Parasite Type ID")
        @Order(6)
        public int maxParasiteId = 0;

        @Config.Comment("Chance to spawn a Beckon when a parasite is killed")
        @Config.Name("Reinforcement System Chance")
        @Order(7)
        public double reinforcementChance = 0;

        @Config.Comment("Chance for stage I nexus parasites to fail to grow")
        @Config.Name("Nexus Grow Stun Chance - Stage I")
        @Order(8)
        public float nexusGrowStunChanceOne = 0;

        @Config.Comment("Chance for stage II nexus parasites to fail to grow")
        @Config.Name("Nexus Grow Stun Chance - Stage II")
        @Order(9)
        public float nexusGrowStunChanceTwo = 0;

        @Config.Comment("Chance for stage III nexus parasites to fail to grow")
        @Config.Name("Nexus Grow Stun Chance - Stage III")
        @Order(10)
        public float nexusGrowStunChanceThree = 0;

        @Config.Comment("One in X to spawn a Beckon on Infested Block Residue")
        @Config.Name("Odds Residue Spawns Beckon")
        @Order(11)
        public int residueOdds = 0;

        @Config.Comment("Death bonus value used if Collective Consciousness is enabled")
        @Config.Name("Scent Death Bonus")
        @Order(12)
        public int scentDeathBonus = 0;

        @Config.Comment("Reaction bonus value used for a scent to go active")
        @Config.Name("Scent Reaction Bonus")
        @Order(13)
        public int scentReactionBonus = 0;

        @Config.Comment("Chance for an entity to spawn with COTH I")
        @Config.Name("Mobs Spawn With COTH Chance")
        @Order(14)
        public double cothSpawnChance = 0;

        @Config.Comment("Chance for crop grow to be stunned")
        @Config.Name("Crop Grow Stunned")
        @Order(15)
        public double cropGrowStunned = 0;

        @Config.Comment({"Max number of origins in the dimension.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Origin Cap")
        @SRPVersions(since = "1.10.0")
        @Order(16)
        public int originCap = -1;

        @Config.Comment({"Daily bonus to origin health.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Origin Bonus Health")
        @SRPVersions(since = "1.10.0")
        @Order(17)
        public double originBonusHealth = -1;

        @Config.Comment({"Daily bonus to origin size.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Origin Bonus Size")
        @SRPVersions(since = "1.10.0")
        @Order(18)
        public double originBonusSize = -1;

        @Config.Comment({"Health multiplier of vectors.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Vector Health Bonus")
        @SRPVersions(since = "1.10.2")
        @Order(19)
        public int vectorHealthBonus = -1;

        @Config.Comment({"Max points vectors give per day.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Vector Point Cap")
        @SRPVersions(since = "1.10.2")
        @Order(20)
        public int vectorPointCap = -1;

        @Config.Comment({
                "Dislodgements that can trigger in this phase, \"all\" for all of them. Phase 0 never has dislodgements.",
                "\"default\": use SRP's list of this phase (of phase 10 for phases above 10)"
        })
        @Config.Name("Dislodgements")
        @SRPVersions(since = "1.10.11")
        @Order(21)
        public String[] dislodgements = {MorePhasesConfig.SRP_DEFAULT};

        @Config.Comment({"Multiplier for the duration of dislodgements.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Dislodgement Duration Multiplier")
        @SRPVersions(since = "1.10.11")
        @Order(22)
        public double disloDurationMultiplier = -1;

        @Config.Comment({"Multiplier for the cooldown of dislodgements.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Dislodgement Cooldown Multiplier")
        @SRPVersions(since = "1.10.11")
        @Order(23)
        public double disloCooldownMultiplier = -1;

        @Config.Comment({"Multiplier for the point cost of dislodgements.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Dislodgement Point Cost Multiplier")
        @SRPVersions(since = "1.10.11")
        @Order(24)
        public double disloCostMultiplier = -1;

        @Config.Comment({"Multiplier for the effect value of dislodgements.", MorePhasesConfig.SRP_VALUE_COMMENT})
        @Config.Name("Dislodgement Value Multiplier")
        @SRPVersions(since = "1.10.11")
        @Order(25)
        public double disloValueMultiplier = -1;

        public float getNexusGrowStunChance(int stage) {
            switch (stage) {
                case 1: return this.nexusGrowStunChanceOne;
                case 2: return this.nexusGrowStunChanceTwo;
                case 3: return this.nexusGrowStunChanceThree;
                default: return 0;
            }
        }
    }

    public static class PhaseSpawnEntry {
        @Config.Name("Phases")
        @Order(0)
        public String phases = "";

        @Config.Name("Mob")
        @Order(1)
        public String mob = "";

        @Config.Name("Min Group Count")
        @Order(2)
        public int minGroup = 1;

        @Config.Name("Max Group Count")
        @Order(3)
        public int maxGroup = 1;

        @Config.Name("Weight")
        @Order(4)
        public int weight = 1;

        public PhaseSpawnEntry() {}

        public PhaseSpawnEntry(String phases, String mob, int minGroup, int maxGroup, int weight) {
            this.phases = phases;
            this.mob = mob;
            this.minGroup = minGroup;
            this.maxGroup = maxGroup;
            this.weight = weight;
        }
    }
}
