package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class ParaBiomeFixes {
    public static final String NAME = "Parasite Biome";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Fully overhauls the parasite biome spread logic to make it more performant. If there are other mods that use mixins with the biome spread system, there will be incompatibilities.\n" +
            "Includes a fix for ore blocks turning into Pestilent Ore Blocks.\n" +
            "Incompatible with Cotesia Glomerata")
    @Config.Name(BIOME_SPREAD_PERFORMANCE_OVERHAUL)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean biomeSpreadOverhaul = true;
    public static final String BIOME_SPREAD_PERFORMANCE_OVERHAUL = "Biome Spread Performance Overhaul";

    @Config.Comment("SRParasites.cfg has two options for para biome spreading speed (cooldown+block limit), but those don't get applied. Set to true to fix that")
    @Config.Name(FIX_PARASITIC_BIOME_SPREADING_LIMIT)
    @Order(1)
    public boolean fixBiomeSpreadingLimit = false;
    public static final String FIX_PARASITIC_BIOME_SPREADING_LIMIT = "Fix Parasitic Biome spreading limit";

    @Config.Comment("Parasite Bush and Vines will force load chunks when a parasite biome is growing. This stops the force loading. Moved from RLMixins (thanks fonny!)")
    @Config.Name(FIX_PARASITE_BUSH_GENERATION_LAG)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(2)
    public boolean fixBiomeBushLag = true;
    public static final String FIX_PARASITE_BUSH_GENERATION_LAG = "Fix Parasite Bush Generation Lag";

    @Config.Comment("SRP sends a new network packet for every individual block position that gets turned into parasitic biome or back to plains. This fix sends one bigger packet instead, for performance.")
    @Config.Name(FIX_SRP_BIOME_PACKET)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean fixBiomePacket = true;
    public static final String FIX_SRP_BIOME_PACKET = "Fix SRP Biome Packet";

    @Config.Comment("Colony buildings (and the flesh pillars they stand on) no longer overwrite node/colony cores or source portals.\n" +
            "Without this, colonies can replace their own core while building.")
    @Config.Name(FIX_COLONY_BUILDINGS_REPLACING_CORES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.11")
    @Order(4)
    public boolean fixColonyBuildingsReplacingCores = true;
    public static final String FIX_COLONY_BUILDINGS_REPLACING_CORES = "Fix Colony Buildings Replacing Cores";

    @Config.Comment("Colony buildings fill their floors by walking outwards until they hit their own wall.\n" +
            "If that wall has a gap, the walk never ends and freezes the server. This limits it to 14 blocks.")
    @Config.Name(FIX_COLONY_BUILDING_ENDLESS_FLOOR)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.11")
    @Order(5)
    public boolean fixColonyBuildingEndlessFloor = true;
    public static final String FIX_COLONY_BUILDING_ENDLESS_FLOOR = "Fix Colony Building Endless Floor";
}
