package srpmixins.config.folders.fixes;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class SpawningFixes {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.bloodmoon.entirespawnfix.json", () -> FermiumRegistryAPI.isModPresent("bloodmoon") && ConfigHandler.fixes.spawning.fixSpawningEntirely);
    }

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
    @Config.Name("Fix Spawning Entirely")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.fixspawning.json", defaultValue = true)
    @Order(0)
    public boolean fixSpawningEntirely = true;

    @Config.Comment("Parasites can't spawn from spawners in base SRP. This fixes it. Reintroduced after moving it to RLMixins")
    @Config.Name("Fix Spawner Block spawning")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.spawnerspawnfix.json", defaultValue = true)
    @Order(1)
    public boolean fixSpawnerSpawns = true;

    @Config.Comment("SRP disables certain parasites until a colony is created. This also happens though if colonies aren't even activated, fully locking away certain parasites (preeminents by default). This makes SRP ignore the colony lock if colonies are disabled.\n" +
            "WARNING: SRP has preeminents in the default phase spawning lists for phase 3 and beyond. If you enable this fix, you will need to change your SRP defaults. Preeminents should only spawn in parasite biomes and/or late phases like 9/10.")
    @Config.Name("Fix Colony Lock - requires SRP config change")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.cololockfix.json", defaultValue = false)
    //TODO: maybe just delete that
    @Order(2)
    public boolean fixColonyLock = false;

    @Config.Comment("SRP allows to disable certain parasites until a certain phase in a certain dimension is reached. This also happens though if phases aren't even activated, fully locking away certain parasites. This makes SRP ignore the evolution lock if evolution is disabled.")
    @Config.Name("Fix Evolution Lock")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.evolockfix.json", defaultValue = true)
    @Order(3)
    public boolean fixEvolutionLock = true;

    @Config.Comment("If custom phase spawner is disabled, SRP checks for min and max type id of parasites per phase to spawn them. Different than with the custom spawner though, it also checks those ids for parasite biome spawns, which can make parasite biomes feel very empty. This makes the parasite biome ignore the min and max id and instead just spawn its config-set parasites no matter the phase.")
    @Config.Name("Fix Parasite Biome Spawns")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.parabiomespawns.json", defaultValue = true)
    @Order(4)
    public boolean fixBiomeSpawnsNoCustom = true;

    @Config.Comment("Colony Carrier has type id 31, making it equal to primitive mobs for phases enabled but custom phase spawner disabled. This will fix it to have a type id of 63, making it equal to other ground preeminents, making it spawn in phases 8-10 by default.")
    @Config.Name("Fix Colony Carrier Type Id")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.colocarriertypefix.json", defaultValue = true)
    @Order(5)
    public boolean fixColonyCarrierTypeId = true;

    @Config.Comment("If SRParasitesWorld.cfg \"Colony Parasite Values Biome\" is enabled, spawns in Parasite Biome would NEVER allow colony-locked parasites (default: preeminents) no matter how many colonies have been established in the world.\n" +
            "This fix makes it then use the actual colony point requirements set in SRParasitesWorld.cfg \"Colony Parasite Values\" instead.")
    @Config.Name("Fix Colony Lock in Para Biome")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.colofixinbiome.json", defaultValue = true)
    @Order(6)
    public boolean fixColoLockInParaBiome = true;

    @Config.Comment("Waves and Shockwaves are normal Parasite Entities and thus get lots of normal parasite behavior, for example the ability to target any mob once the phase is above phase total slaughter. This makes the wave instantly die though. This fixes it.")
    @Config.Name("Fix Wave Entities Early Death")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.wavefix.json", defaultValue = true)
    @Order(7)
    public boolean fixWaveRetargeting = true;

    @Config.Comment("Make Primitive Devourer and Assimilated Squid spawn correctly in water")
    @Config.Name("Enable Water Spawns")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.waterspawns.json", defaultValue = true)
    @Order(8)
    public boolean enableWaterSpawns = true;

    @Config.Comment("Parasites spawning with colony bonus health get healed to their base max health, ignoring any other max health bonuses they already have. This makes them spawn with full health.")
    @Config.Name("Fix Colony Bonus Health Not Full")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.colonybonusfullheal.json", defaultValue = true)
    @Order(9)
    public boolean fixColonyBonusFullHeal = true;
}
