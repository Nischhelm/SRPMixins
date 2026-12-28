package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class InfestationFixes {
    public static final String NAME = "Infestation and Deterrents";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Fix beckons reverting all the infested blocks around them on stage increase if evolution is disabled.\n" +
            "This also fixes dying higher stage beckons reverting infested blocks (if evolution is disabled) ignoring the SRP config \"Reinforcement System Block Revert Stage\" value, which would only allow reversion if the infested blocks were made by beckons with stage lower or equal to the config value.")
    @Config.Name(FIX_INFESTED_BLOCK_REVERSION)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean fixInfestedBlockReversion = true;
    public static final String FIX_INFESTED_BLOCK_REVERSION = "Fix Infested Block Reversion";

    @Config.Comment("SRP only uses the Beckon Stage III Infestation Limits (in SRParasitesMobs.cfg) instead of limiting the infestation spread by beckon stage, essentially ignoring the stage I and stage II config values. This fixes it.")
    @Config.Name(FIX_BLOCK_INFESTATION_LIMIT)
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixInfestedBlockLimit = true;
    public static final String FIX_BLOCK_INFESTATION_LIMIT = "Fix Block Infestation Limit";

    @Config.Comment("When Beckons stand inside infested grass, they will not be able to propagate their new stage (after upgrade) to the infested blocks around them, making some infestation mechanics not work properly in those cases. This fixes it.")
    @Config.Name(FIX_BLOCK_INFESTATION_BECKON_UPGRADE)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixKyphosisInfestation = true;
    public static final String FIX_BLOCK_INFESTATION_BECKON_UPGRADE = "Fix Block Infestation Beckon Upgrade";

    @Config.Comment("If Dispatcher Nidus blocks are removed by unusual ways, the tile entity stays behind and will keep spawning a new dispatcher every second, or increase points massively if there already is a dispatcher nearby. This fix removes the tile entity correctly.")
    @Config.Name(FIX_INFINITE_DISPATCHERS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean fixInfiniteDispatchers = true;
    public static final String FIX_INFINITE_DISPATCHERS = "Fix Infinite Dispatchers";

    @Config.Comment("Stationary parasites like Beckons and Dispatchers try to walk to nearby light sources to break them. With their default movement speed of 0 this does nothing, but if they gain movement speed they start walking. This fix stops them from trying to move.")
    @Config.Name(FIX_STATIONARY_PARASITES_WALKING_TO_LIGHTS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.11")
    @Order(4)
    public boolean fixStationaryWalkingToLights = true;
    public static final String FIX_STATIONARY_PARASITES_WALKING_TO_LIGHTS = "Fix Stationary Parasites Walking To Lights";
}
