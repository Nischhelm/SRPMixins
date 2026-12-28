package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class SpawningFixes {
    public static final String NAME = "Spawning";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Fully overhauls the SRP spawning system.\n" +
            "SRP spawns parasites just to cancel the spawns right afterwards in various situations.\n" +
            "This slows down hostile mob spawning and takes up performance for no reason, even in dimensions where parasites aren't even allowed to spawn.\n" +
            "It also does mob cap counts for every single spawn instead of doing what vanilla does and doing a mob cap check for every spawn attempt (which can include multiple spawn packs).\n" +
            "It's also just very hard to read and includes various oversights due to being so spread out throughout the SRP code.\n" +
            "This fix puts the whole spawning logic into one place, auto fixes some bugs and fixes the aforementioned issues.\n" +
            "Automatically includes the following fixes (and probably others i haven't even spotted):\n" +
            "\t- \"Fix Parasite Biome Spawns\"\n" +
            "\t- \"Fix Colony Lock in Para Biome\"\n" +
            "\t- Auto fixes Quark Soul Beads being effectively incompat with SRP\n" +
            "Nerd info: This is done by adding a whole new spawning group PARASITE on top of the existing HOSTILE, PASSIVE, AMBIENT and WATER_CREATURE spawning groups, \n" +
            "and modifying the potentialSpawnEvent instead of the checkSpawnEvent."
    )
    @Config.Name(FIX_SPAWNING_ENTIRELY)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean fixSpawningEntirely = true;
    public static final String FIX_SPAWNING_ENTIRELY = "Fix Spawning Entirely";

    @Config.Comment("Parasites can't spawn from spawners in base SRP. This fixes it. Reintroduced after moving it to RLMixins")
    @Config.Name(FIX_SPAWNER_BLOCK_SPAWNING)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixSpawnerSpawns = true;
    public static final String FIX_SPAWNER_BLOCK_SPAWNING = "Fix Spawner Block spawning";

    @Config.Comment("SRP disables certain parasites until a colony is created. This also happens though if colonies aren't even activated, fully locking away certain parasites (preeminents by default). This makes SRP ignore the colony lock if colonies are disabled.\n" +
            "WARNING: SRP has preeminents in the default phase spawning lists for phase 3 and beyond. If you enable this fix, you will need to change your SRP defaults. Preeminents should only spawn in parasite biomes and/or late phases like 9/10.")
    @Config.Name(FIX_COLONY_LOCK_REQUIRES_SRP_CONFIG_CHANGE)
    @Config.RequiresMcRestart
    //TODO: maybe just delete that
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixColonyLock = false;
    public static final String FIX_COLONY_LOCK_REQUIRES_SRP_CONFIG_CHANGE = "Fix Colony Lock - requires SRP config change";

    @Config.Comment("SRP allows to disable certain parasites until a certain phase in a certain dimension is reached. This also happens though if phases aren't even activated, fully locking away certain parasites. This makes SRP ignore the evolution lock if evolution is disabled.")
    @Config.Name(FIX_EVOLUTION_LOCK)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean fixEvolutionLock = true;
    public static final String FIX_EVOLUTION_LOCK = "Fix Evolution Lock";

    @Config.Comment("If custom phase spawner is disabled, SRP checks for min and max type id of parasites per phase to spawn them. Different than with the custom spawner though, it also checks those ids for parasite biome spawns, which can make parasite biomes feel very empty. This makes the parasite biome ignore the min and max id and instead just spawn its config-set parasites no matter the phase.")
    @Config.Name(FIX_PARASITE_BIOME_SPAWNS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public boolean fixBiomeSpawnsNoCustom = true;
    public static final String FIX_PARASITE_BIOME_SPAWNS = "Fix Parasite Biome Spawns";

    @Config.Comment("Colony Carrier has type id 31, making it equal to primitive mobs for phases enabled but custom phase spawner disabled. This will fix it to have a type id of 63, making it equal to other ground preeminents, making it spawn in phases 8-10 by default.")
    @Config.Name(FIX_COLONY_CARRIER_TYPE_ID)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(5)
    public boolean fixColonyCarrierTypeId = true;
    public static final String FIX_COLONY_CARRIER_TYPE_ID = "Fix Colony Carrier Type Id";

    @Config.Comment("If SRParasitesWorld.cfg \"Colony Parasite Values Biome\" is enabled, spawns in Parasite Biome would NEVER allow colony-locked parasites (default: preeminents) no matter how many colonies have been established in the world.\n" +
            "This fix makes it then use the actual colony point requirements set in SRParasitesWorld.cfg \"Colony Parasite Values\" instead.")
    @Config.Name(FIX_COLONY_LOCK_IN_PARA_BIOME)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(6)
    public boolean fixColoLockInParaBiome = true;
    public static final String FIX_COLONY_LOCK_IN_PARA_BIOME = "Fix Colony Lock in Para Biome";

    @Config.Comment("Waves and Shockwaves are normal Parasite Entities and thus get lots of normal parasite behavior, for example the ability to target any mob once the phase is above phase total slaughter. This makes the wave instantly die though. This fixes it.")
    @Config.Name(FIX_WAVE_ENTITIES_EARLY_DEATH)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(7)
    public boolean fixWaveRetargeting = true;
    public static final String FIX_WAVE_ENTITIES_EARLY_DEATH = "Fix Wave Entities Early Death";

    @Config.Comment("Make Primitive Devourer and Assimilated Squid spawn correctly in water")
    @Config.Name(ENABLE_WATER_SPAWNS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(8)
    public boolean enableWaterSpawns = true;
    public static final String ENABLE_WATER_SPAWNS = "Enable Water Spawns";

    @Config.Comment("Parasites spawning with colony bonus health get healed to their base max health, ignoring any other max health bonuses they already have. This makes them spawn with full health.")
    @Config.Name(FIX_COLONY_BONUS_HEALTH_NOT_FULL)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.11")
    @Order(9)
    public boolean fixColonyBonusFullHeal = true;
    public static final String FIX_COLONY_BONUS_HEALTH_NOT_FULL = "Fix Colony Bonus Health Not Full";
}
