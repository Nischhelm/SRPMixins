package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.IntRange;
import srpmixins.config.folders.TweaksConfig;

public class SourceDimConfig {
    public static final String NAME = "Source Dimension";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Global toggle for the source dimension WIP")
    @Config.Name(ENABLE_SOURCE_DIMENSION)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean isEnabled = false;
    public static final String ENABLE_SOURCE_DIMENSION = "Enable Source Dimension";

    @Config.Comment("Dimension id of the source dimension. Change it if another mod already uses this id.")
    @Config.Name("Dimension ID")
    @Config.RequiresMcRestart
    @Order(1)
    public int dimensionId = 254;

    @Config.Comment("Big Ball portals between the overworld and the source dimension")
    @Config.Name("Portals")
    @Order(2)
    public PortalConfig portals = new PortalConfig();

    @Config.Comment("Root organs: the cores of nodes and colonies, grown into the source dimension")
    @Config.Name("Roots")
    @Order(3)
    public RootConfig roots = new RootConfig();

    @Config.Comment("Biomes of the source dimension")
    @Config.Name("Biomes")
    @Order(4)
    public BiomeConfig biomes = new BiomeConfig();

    @Config.Comment("Ruins, fossils, colony buildings and other structures of the source dimension. Only affect newly generated chunks.")
    @Config.Name("Structures")
    @Order(5)
    public StructureConfig structures = new StructureConfig();

    @Config.Comment("Light, sound and fog of the source dimension (client side)")
    @Config.Name("Atmosphere")
    @Order(6)
    public AtmosphereConfig atmosphere = new AtmosphereConfig();

    public static class PortalConfig {
        @Config.Comment("Whether mobs (including parasites) can travel through the portals. Players always can.")
        @Config.Name("Mobs Can Use Portals")
        public boolean mobsCanUsePortals = true;

        @Config.Comment("Big Balls (the portals) are this many times as common in the source dimension as SRP's \"Biome Bigball chance\" makes them in the overworld.\n" +
                "Only affects newly generated chunks.")
        @Config.Name("Big Ball Multiplier")
        @Config.RangeDouble(min = 0)
        public double bigBallMultiplier = 5.0D;
    }

    public static class RootConfig {
        @Config.Comment("Nodes and colonies in these dimensions grow a root organ in the source dimension.\n" +
                "Their core can then only be destroyed there, which kills the node/colony and lets the parasite biome recede.\n" +
                "A portal Big Ball grows next to them, leading to the root.")
        @Config.Name("Root Organ Dimensions")
        public int[] rootDimensions = {0, -1, 1};

        @Config.Comment("Message sent to all players in the node's dimension and in the source dimension when a node's root gets destroyed. Empty to disable.")
        @Config.Name("Node Death Message")
        public String nodeDeathMessage = "The corruption recedes. A node has withered away.";

        @Config.Comment("Message sent to all players in the colony's dimension and in the source dimension when a colony's root gets destroyed. Empty to disable.")
        @Config.Name("Colony Death Message")
        public String colonyDeathMessage = "The hive falls silent. A colony has withered away.";

        @Config.Comment("Ticks it takes for a dead node's parasite biome to recede from the node to the edge of its area (54000 = 45 minutes)")
        @Config.Name("Recede Duration")
        @Config.RangeInt(min = 1)
        public int recedeDuration = 54000;

        @Config.Comment("Whether infested blocks decay while the biome recedes (living soil and flesh turn to draining water, parasite plants rot away, parasite stone crumbles to cobblestone).\n" +
                "If disabled, only the biome changes back.")
        @Config.Name("Recede Blocks")
        public boolean recedeBlocks = true;

        @Config.Comment("Mining a root's core sets off an alarm that keeps calling the parasites within this many blocks to the core")
        @Config.Name("Alert Radius")
        @Config.RangeDouble(min = 0)
        public double alertRadius = 48.0D;

        @Config.Comment("How many parasites the alarm calls per tick. Lower values spread the pathfinding cost over more ticks.")
        @Config.Name("Alerts Per Tick")
        @Config.RangeInt(min = 1)
        public int alertsPerTick = 3;

        @Config.Comment("Ticks a root's alarm keeps going after a player last started mining its core")
        @Config.Name("Alarm Duration")
        @Config.RangeInt(min = 0)
        public int alarmDuration = 600;

        @Config.Comment("Ticks between the alarm's calls to the parasites")
        @Config.Name("Alarm Interval")
        @Config.RangeInt(min = 1)
        public int alarmInterval = 60;

        @Config.Comment("The portal Big Ball next to a node/colony grows between these many blocks away from its core")
        @Config.Name("Node Portal Ball Distance")
        public IntRange portalBallDistance = new IntRange(14, 22);

        @Config.Comment("The portal Big Ball next to a root in the source dimension grows between these many blocks away from the root's spike")
        @Config.Name("Root Portal Ball Distance")
        public IntRange rootPortalBallDistance = new IntRange(30, 45);

        @Config.Comment("Length of a root's spike, from the cavern ceiling to its tip. Min is at least 4.\n" +
                "It reaches down almost to the cavern floor, but at most the max. Caverns too low for the min get a pit dug into their floor.")
        @Config.Name("Root Spike Length")
        public IntRange rootSpikeLength = new IntRange(45, 80);
    }

    public static class BiomeConfig {
        @Config.Comment("Size of the biome regions. 1 is the default, 2 makes them twice as big. Only affects newly generated chunks.")
        @Config.Name("Region Size")
        @Config.RangeDouble(min = 0.1)
        public double regionSize = 1.0D;

        @Config.Comment("How much of the dimension are the special biomes, the rest stays SRP's parasite biome.\n" +
                "1 is the default (a bit more than half), higher values give more special biomes. Only affects newly generated chunks.")
        @Config.Name("Special Biome Amount")
        @Config.RangeDouble(min = 0.1)
        public double specialBiomeAmount = 1.0D;

        @Config.Name("Parasite Biome")
        public SingleBiome parasite = new SingleBiome("", 1.0D, 0.0D, 1.0D);
        @Config.Name("Bone Fields")
        public SingleBiome boneFields = new SingleBiome("A8A49C", 1.0D, 0.0D, 0.35D);
        @Config.Name("Flesh Swamp")
        public SingleBiome fleshSwamp = new SingleBiome("8C1410", 1.0D, 0.2D, 1.3D);
        @Config.Name("Brood Hollows")
        public SingleBiome broodHollows = new SingleBiome("2A3110", 1.0D, 0.5D, 1.0D);
        @Config.Name("Colony Wastes")
        public SingleBiome colonyWastes = new SingleBiome("", 0.35D, 0.0D, 0.5D);
    }

    public static class SingleBiome {
        @Config.Comment("Fog color as hex (RRGGBB), empty to keep SRP's parasite fog color")
        @Config.Name("Fog Color")
        public String fogColor;

        @Config.Comment("Multiplier for how thick SRP's parasite fog is in this biome")
        @Config.Name("Fog Density")
        @Config.RangeDouble(min = 0)
        public double fogDensity;

        @Config.Comment("Chance for every natural parasite spawn to bring a second one of the same kind")
        @Config.Name("Extra Spawn Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double extraSpawnChance;

        @Config.Comment("Multiplier for SRP's growth (trees, flowers, bushes, ...) on the floors. Only affects newly generated chunks.")
        @Config.Name("Growth Multiplier")
        @Config.RangeDouble(min = 0)
        public double growthMultiplier;

        /** BetterConfig needs this to copy the category */
        public SingleBiome() {}

        public SingleBiome(String fogColor, double fogDensity, double extraSpawnChance, double growthMultiplier) {
            this.fogColor = fogColor;
            this.fogDensity = fogDensity;
            this.extraSpawnChance = extraSpawnChance;
            this.growthMultiplier = growthMultiplier;
        }
    }

    public static class StructureConfig {
        @Config.Comment("Villages (digested ruins) are this many chunks apart on average. Must be more than 8.")
        @Config.Name("Village Distance")
        @Config.RangeInt(min = 9)
        public int villageDistance = 24;

        @Config.Comment("Chance for each village block at the bottom of a building to be eaten away")
        @Config.Name("Village Decay")
        @Config.RangeDouble(min = 0, max = 1)
        public double villageDecay = 0.1D;

        @Config.Comment("Extra decay chance per block above the bottom of a building, so roofs collapse first")
        @Config.Name("Village Decay Per Height")
        @Config.RangeDouble(min = 0, max = 1)
        public double villageDecayPerHeight = 0.07D;

        @Config.Comment("Strongholds (starting just below the surface, reaching down into the caverns) are this many chunks apart on average. Must be more than 16.")
        @Config.Name("Stronghold Distance")
        @Config.RangeInt(min = 17)
        public int strongholdDistance = 64;

        @Config.Comment("Chance for each stronghold block to be eaten away")
        @Config.Name("Stronghold Decay")
        @Config.RangeDouble(min = 0, max = 1)
        public double strongholdDecay = 0.12D;

        @Config.Comment("Chance per chunk for a fossil in the caverns (6x in the bone fields)")
        @Config.Name("Fossil Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double fossilChance = 0.02D;

        @Config.Comment("Chance per chunk for an SRP colony building in the colony wastes (they don't generate anywhere else)")
        @Config.Name("Colony Building Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double colonyBuildingChance = 0.4D;

        @Config.Comment("Chance per chunk for a deadblood lake on a cavern floor (affected by the biome)")
        @Config.Name("Cavern Lake Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double cavernLakeChance = 0.2D;

        @Config.Comment("Chance per chunk for a deadblood lake on the surface (affected by the biome)")
        @Config.Name("Surface Lake Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double surfaceLakeChance = 0.08D;

        @Config.Comment("Chance per chunk in the bone fields for a giant jaw: a row of huge teeth on an arc")
        @Config.Name("Giant Jaw Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double giantJawChance = 0.03D;
    }

    public static class AtmosphereConfig {
        @Config.Comment("Light level of eye bushes in the source dimension (0-15, 0 to disable)")
        @Config.Name("Eye Bush Light")
        @Config.RangeInt(min = 0, max = 15)
        public int eyeBushLight = 10;

        @Config.Comment("Whether parasite sounds play every now and then around the player in the source dimension")
        @Config.Name("Ambient Sounds")
        public boolean ambientSounds = true;

        @Config.Comment("Average ticks between two ambient sounds")
        @Config.Name("Ambient Sound Interval")
        @Config.RangeInt(min = 1)
        public int ambientSoundInterval = 240;

        @Config.Comment("Volume of the ambient sounds. Above 1 makes them audible from further away, not louder.")
        @Config.Name("Ambient Sound Volume")
        @Config.RangeDouble(min = 0)
        public double ambientSoundVolume = 1.5D;

        @Config.Comment("How thick SRP's parasite fog gets in the source dimension, used instead of SRP's \"Biome Fog Density\" (srparasitesworld.cfg). 0 disables it.\n" +
                "Needs the multiplayer fog fix. The biomes' fog density multipliers apply on top of this.")
        @Config.Name("Fog Density")
        @Config.RangeDouble(min = 0, max = 1)
        public double fogDensity = 0.06D;

        @Config.Comment("How fast the fog color and density change when entering another biome. Share of the way per tick, 1 is instant.")
        @Config.Name("Fog Transition Speed")
        @Config.RangeDouble(min = 0.001, max = 1)
        public double fogTransitionSpeed = 0.04D;
    }
}
