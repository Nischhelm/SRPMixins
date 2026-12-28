package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class CothFixes {
    public static final String NAME = "Call of the Hive";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Fixes the srpcothimmunity tag (basically counting coth lvls) getting incremented for coth immune mobs, making them not immune anymore")
    @Config.Name(FIX_SRPCOTHIMMUNITY_TAG)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean fixSrpCothImmunity = true;
    public static final String FIX_SRPCOTHIMMUNITY_TAG = "Fix srpcothimmunity tag";

    @Config.Comment("If setting SRP config min assimilations required to spawn for a specific parasite, setting it to 0 will still not auto allow that spawn. This fixes it.")
    @Config.Name(FIX_MIN_ASSIMILATIONS_ZERO)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixMinAssimilations = true;
    public static final String FIX_MIN_ASSIMILATIONS_ZERO = "Fix Min Assimilations Zero";


    @Config.Comment("Feral Bears couldn't get created from assimilated ones upgrading or from gnats. This fixes it.")
    @Config.Name(FIX_FERAL_BEAR_CREATION)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixFeralBearCreation = true;
    public static final String FIX_FERAL_BEAR_CREATION = "Fix Feral Bear Creation";

    @Config.Comment("Fixes mobs not checking for visibility when trying to spread COTH onto other mobs that have camouflage.\n" +
            "Also fixes assimilated mobs never checking for visibility when infecting nearby mobs")
    @Config.Name(FIX_INFECT_NEARBY_VISIBILITY)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean fixInfectNearby = true;
    public static final String FIX_INFECT_NEARBY_VISIBILITY = "Fix Infect Nearby Visibility";

    @Config.Comment("When mobs convert due to COTH without a parasite attacking them, vanilla onDeath is not called for the entitiy. \n" +
            "This for example leads to dead pets not notifying their owner about their death in chat and mobs with inventories (donkeys etc) not dropping the contents of their inventories. \n" +
            "This fix calls onDeath and cancels the normal mob drops that would result in calling onDeath.")
    @Config.Name(CALL_ONDEATH_WHEN_CONVERTING)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public boolean fixCothOnDeath = true;
    public static final String CALL_ONDEATH_WHEN_CONVERTING = "Call OnDeath when converting";

    @Config.Comment("Camouflage has a chance to protect against COTH (default: 70%). Since a lot of effects try to apply COTH every single tick, any chance to protect against COTH will fail in less than a second.\n" +
            "This fix makes Camouflage only check once whether it protects against COTH and then either protect or not protect for the entire duration.\n" +
            "This will also not apply Camouflage to mobs that already have COTH, which gives a small ability to check if a mob has low stage COTH (otherwise green particles)\n" +
            "NOTE: Camouflage only protects against COTH from some sources, not from all of them. Those sources are\n" +
            "- getting attacked by a parasite (except rupter)\n" +
            "- standing on gore/remain\n" +
            "- mobs & assimilated paras spreading COTH to nearby")
    @Config.Name(FIX_CAMOUFLAGE)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(5)
    public boolean fixCamouflage = true;
    public static final String FIX_CAMOUFLAGE = "Fix Camouflage";

    @Config.Comment("Assimilated mobs with a high enough killcount (SRP default config: 60) are supposed to turn into their feral forms, but this doesn't work in SRP. This fixes it.\n" +
            "Note: this will still only rarely happen, as the more usual thing is the assimilated mob having enough killcount to melt with 3 other nearby Assimilateds to moving flesh.")
    @Config.Name(FIX_ASSIM_TURN_TO_FERAL)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(6)
    public boolean fixSimTurnToFeral = true;
    public static final String FIX_ASSIM_TURN_TO_FERAL = "Fix Assim turn to Feral";

    @Config.Comment("Assimilated mobs only spawn naturally once enough of them have been created through assimilation. \n" +
            "Assimilated Adventurers are created by players dying with COTH. \n" +
            "However, this doesn't increase the number of total assimilations for Assimilated Adventurers, leading to them being unable to spawn naturally if their config min assimilation value is not 0.")
    @Config.Name(FIX_SIM_ADVENTURER_POINTS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(7)
    public boolean fixSimPlayerCount = true;
    public static final String FIX_SIM_ADVENTURER_POINTS = "Fix Sim Adventurer Points";

    @Config.Comment("SRP has the min assimilation value for sim adventurer use the sim human value. This overwrites it. Requires \"Fix Sim Adventurer Points\"")
    @Config.Name("Sim Adventurer Min Assimilations")
    @SRPVersions(until = "1.10.0")
    @Order(8)
    public int assimPlayerMinAssimilations = 5;

    @Config.Comment({
            "Mobs that picked up items lose those items when they get assimilated, feralised or hijacked without dying first (for example through COTH or Gnats).",
            "This fix makes them drop their picked up items when converting."
    })
    @Config.Name(DROP_PICKED_UP_ITEMS_ON_CONVERSION)
    @Config.RequiresMcRestart
    @Order(9)
    public boolean fixConversionPickupDrops = true;
    public static final String DROP_PICKED_UP_ITEMS_ON_CONVERSION = "Drop Picked Up Items on Conversion";
}
