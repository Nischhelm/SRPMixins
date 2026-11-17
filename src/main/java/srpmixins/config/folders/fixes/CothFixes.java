package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class CothFixes {
    @Config.Comment("Fixes the srpcothimmunity tag (basically counting coth lvls) getting incremented for coth immune mobs, making them not immune anymore")
    @Config.Name("Fix srpcothimmunity tag")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.cothimmunityfix.json", defaultValue = true)
    @Order(0)
    public boolean fixSrpCothImmunity = true;

    @Config.Comment("If setting SRP config min assimilations required to spawn for a specific parasite, setting it to 0 will still not auto allow that spawn. This fixes it.")
    @Config.Name("Fix Min Assimilations Zero")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.minassimilations.json", defaultValue = true)
    @Order(1)
    public boolean fixMinAssimilations = true;


    @Config.Comment("Feral Bears couldn't get created from assimilated ones upgrading or from gnats. This fixes it.")
    @Config.Name("Fix Feral Bear Creation")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.feraliseferbears.json", defaultValue = true)
    @Order(2)
    public boolean fixFeralBearCreation = true;

    @Config.Comment("Fixes mobs not checking for visibility when trying to spread COTH onto other mobs that have camouflage.\n" +
            "Also fixes assimilated mobs never checking for visibility when infecting nearby mobs")
    @Config.Name("Fix Infect Nearby Visibility")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.infectnearbyfix.json", defaultValue = true)
    @Order(3)
    public boolean fixInfectNearby = true;

    @Config.Comment("When mobs convert due to COTH without a parasite attacking them, vanilla onDeath is not called for the entitiy. \n" +
            "This for example leads to dead pets not notifying their owner about their death in chat and mobs with inventories (donkeys etc) not dropping the contents of their inventories. \n" +
            "This fix calls onDeath and cancels the normal mob drops that would result in calling onDeath.")
    @Config.Name("Call OnDeath when converting")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.cothondeath.json", defaultValue = true)
    @Order(4)
    public boolean fixCothOnDeath = true;

    @Config.Comment("Camouflage has a chance to protect against COTH (default: 70%). Since a lot of effects try to apply COTH every single tick, any chance to protect against COTH will fail in less than a second.\n" +
            "This fix makes Camouflage only check once whether it protects against COTH and then either protect or not protect for the entire duration.\n" +
            "This will also not apply Camouflage to mobs that already have COTH, which gives a small ability to check if a mob has low stage COTH (otherwise green particles)\n" +
            "NOTE: Camouflage only protects against COTH from some sources, not from all of them. Those sources are\n" +
            "- getting attacked by a parasite (except rupter)\n" +
            "- standing on gore/remain\n" +
            "- mobs & assimilated paras spreading COTH to nearby")
    @Config.Name("Fix Camouflage")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.camouflagefix.json", defaultValue = true)
    @Order(5)
    public boolean fixCamouflage = true;

    @Config.Comment("Assimilated mobs with a high enough killcount (SRP default config: 60) are supposed to turn into their feral forms, but this doesn't work in SRP. This fixes it.\n" +
            "Note: this will still only rarely happen, as the more usual thing is the assimilated mob having enough killcount to melt with 3 other nearby Assimilateds to moving flesh.")
    @Config.Name("Fix Assim turn to Feral")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.simturntoferalfix.json", defaultValue = true)
    @Order(6)
    public boolean fixSimTurnToFeral = true;

    @Config.Comment("Assimilated mobs only spawn naturally once enough of them have been created through assimilation. \n" +
            "Assimilated Adventurers are created by players dying with COTH. \n" +
            "However, this doesn't increase the number of total assimilations for Assimilated Adventurers, leading to them being unable to spawn naturally if their config min assimilation value is not 0.")
    @Config.Name("Fix Sim Adventurer Points")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.assimplayerfix.json", defaultValue = true)
    @Order(7)
    public boolean fixSimPlayerCount = true;

    @Config.Comment("SRP has the min assimilation value for sim adventurer use the sim human value. This overwrites it. Requires \"Fix Sim Adventurer Points\"")
    @Config.Name("Sim Adventurer Min Assimilations")
    @Order(8)
    public int assimPlayerMinAssimilations = 5;

    @Config.Comment({
            "Mobs that picked up items lose those items when they get assimilated, feralised or hijacked without dying first (for example through COTH or Gnats).",
            "This fix makes them drop their picked up items when converting."
    })
    @Config.Name("Drop Picked Up Items on Conversion")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.conversionpickupdrops.json", defaultValue = true)
    @Order(9)
    public boolean fixConversionPickupDrops = true;
}
