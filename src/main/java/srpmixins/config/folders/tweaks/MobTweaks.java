package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class MobTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.stackcollidingviralslower.json", () -> SRPMixinsConfigHandler.tweaks.mobs.viralStackSpeedOnTouch > -1);
    }

    @Config.Comment("Same thing as the other rules, just using basically all of the possible conditions and more\n" +
            "Available Conditions: mob (list), group, phase, dim, bloodmoon, variant, nodes\n" +
            "(Multiple) Attribute modifiers can be listed per line as [attributename = value @operation]\n" +
            "Where the operation is optional (default: op2 = MULT_TOTAL)\n" +
            "Various commonly used aliases (in upper case) for vanilla stats are available, like ATK for generic.attackDamage. You can also just use the stat name itself.\n" +
            "There are also aliases for the operations 0/1/2, like +, %, x or ADD, MULT_BASE, MULT_TOTAL.\n" +
            "By default only lists the SRP base variant stat multis, which will not be applied if this list is cleared.")
    @Config.Name("Stat Increase Rules")
    @Order(0)
    public List<String> statIncreaseRules = new ArrayList<>(Arrays.asList(
            "[mob = ada_longarms] [variant = SPECIAL] [ATK = 2] [HP = 0.5]",
            "[mob = pri_reeker thrall monarch haunter] [variant = SPECIAL] [ATK = 1.5] [HP = 0.5]",
            "[mob = carrier_colony] [variant = SPECIAL] [ARMOR = 1.5] [SPD = 0.25]"
    ));

    @Config.Comment("SRP uses a very long config for its mobs. Enabling this will store the most common entries in a list here instead and read from there for easier access.\n" +
            "NOTE: You need to restart the game after first enable to have the ingame list be filled.")
    @Config.Name("Enable Mob Configs")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.mobconfigs.json", defaultValue = false)
    @Order(1)
    public boolean enableMobConfig = false;

    @Config.Comment("List for SRP Mob configs, gathered from SRParasitesMobs.cfg for easier and ingame access. \n" +
            "use true/false for enabled\n" +
            "spawnWeight is only used if evolution custom spawner is disabled\n" +
            "some values aren't used, keep those on \"---\"\n" +
            "changing spawnWeight or enabled requires restart to work\n" +
            "Pattern: enabled healthMulti dmgMulti armorMulti knockbackResistanceMulti spawnWeight paraname")
    @Config.Name("SRP Mob Config")
    @Order(2)
    public List<String> mobConfig = new ArrayList<>();

    @Config.Comment({
            "Decreases the drop chance of SRP items per dimension. Dimensions that aren't listed use the default drop chance.",
            "Pattern: dimensionId=dropChanceMultiplier"
    })
    @Config.Name("Parasite Drop Chance Multipliers")
    @Order(3)
    public LinkedHashMap<Integer, Float> dropChanceMultipliers = new LinkedHashMap<>();

    @Config.Comment("Makes Succors deal fixed damage instead of 2 times their creator's damage")
    @Config.Name("Succor Fixed Damage")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.succordamage.json", defaultValue = true)
    @Order(4)
    public boolean succorFixedDamage = true;

    @Config.Comment("How much damage Succors should deal (x6 in Hard mode with x4 multiplier)")
    @Config.Name("Succor Fixed Damage - Dealt Damage")
    @Config.RangeInt(min = 0)
    @Order(5)
    public float fixedSuccorDamage = 30;

    @Config.Comment("Makes Arachnida Pullballs have modifiable hit range sizes")
    @Config.Name("Arachnida Pull Hit Range")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.arachnidapullballhit.json", defaultValue = true)
    @Order(6)
    public boolean changeArachnidaPull = true;

    @Config.Comment("How big of an area to scan for impacts with entities for the primitive arachnidas pullball. The value is what is added on top of the actual sidelength of the projectiles bounding box, so 0 would be using only its own bounding box.")
    @Config.Name("Arachnida Pull Hit Range - Primitive")
    @Config.RangeDouble(min = 0)
    @Order(7)
    public float primArachPullBallHit = 2F;

    @Config.Comment("How big of an area to scan for impacts with entities for the adapted arachnidas pullball. The value is what is added on top of the actual sidelength of the projectiles bounding box, so 0 would be using only its own bounding box.")
    @Config.Name("Arachnida Pull Hit Range - Adapted")
    @Config.RangeInt(min = 0)
    @Order(8)
    public float adaArachPullBallHit = 2.5F;

    @Config.Comment("Green (virulent) parasites stack viral on entities when they are touching them. This config value limits this to once per x ticks. By default, SRP allows it every tick (config = 1). Set to -1 to disable.\n" +
            "Note: this also applies to buglins stacking up COTH when touching them.\n" +
            "Note: primitive mobs only apply viral for 2 seconds (40 ticks) so increasing this value too much will remove the stacking effect. All other mobs apply for 5 seconds (100 ticks).")
    @Config.Name("Viral stack speed on touch")
    @Config.RangeInt(min = -1, max = 100)
    @Config.RequiresMcRestart
    @Order(9)
    public int viralStackSpeedOnTouch = 10;

    @Config.Comment("Restores the behavior where rupters in low phases will not just ignore players but actively avoid them just like they avoid other mobs.")
    @Config.Name("Rupters Avoid Players")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.ruptersavoidplayers.json", defaultValue = true)
    @Order(10)
    public boolean ruptersAvoidPlayers = true;

    @Config.Comment("Assimilated and Feral Endermen teleport tweaks")
    @Config.Name("Endermen")
    @Order(11)
    public EndermenTweaks endermen = new EndermenTweaks();

    @Config.Comment("Assimilated Squid and Primitive Devourer tweaks")
    @Config.Name("Water Parasites")
    @Order(12)
    public WaterParasiteTweaks waterParasites = new WaterParasiteTweaks();
}
