package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.List;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class ConfigFixes {
    public static final String NAME = "Config Handling";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("SRP parses its config list every single time instead of caching the result. For performance this stores the results instead.")
    @Config.Name(FIX_CONFIG_LIST_PARSING)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean fixConfigListParse = true;
    public static final String FIX_CONFIG_LIST_PARSING = "Fix Config List Parsing";

    @Config.Comment("SRP has a bunch of configs that are not used. This toggle makes them all do what they are supposed to do. List of affected configs:\n" +
            "- Default Phase, Points, CanGain, Can(t)Lose\n" +
            "- Most Phase 9+10 configs (cooldown, killcount plus, scent bonus+reaction, beckon grow penalties, crop grow stunned, mobs spawning with COTH, beckon spawn from residue\n" +
            "- Spawning Rates of certain mobs making them not spawn at all with phases disabled (Monarch, Feral Bear, Light Carrier, Thrall)\n" +
            "- Merging flesh not spawning primitives with reduced health defined via merge config\n" +
            "- Mob Health/Dmg/Armor/KBres multipliers (Gnat, Hijacked Golem, Light Carrier, Worker, Prim Vermin, Feral Bear)\n" +
            "- XP value of sentries and kyphosis not using the deterrent XP value\n" +
            "- Preeminents incorrectly using the Pure value for remain value\n" +
            "- Points over time dimension blacklist\n" +
            "- Min phase for Beckons ignoring summoning cooldown")
    @Config.Name(USE_FORGOTTEN_CONFIGS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(1)
    public boolean useForgottenConfigs = true;
    public static final String USE_FORGOTTEN_CONFIGS = "Use Forgotten Configs";

    @Config.Comment("SRP always uses the same method to treat its various config blacklists. In the case of an empty whitelist (list empty & treatAsWhitelist = true) the list is incorrectly treated as an empty BLACKlist, so instead of \"deny all\" its treated as \"allow all\". This fixes it.")
    @Config.Name(FIX_EMPTY_WHITELISTS_READ_AS_BLACKLISTS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixEmptyWhitelist = true;
    public static final String FIX_EMPTY_WHITELISTS_READ_AS_BLACKLISTS = "Fix Empty Whitelists read as Blacklists";

    @Config.Comment("Migrates the SRP config files of older SRP versions (1.9.6 and newer) to the installed SRP version.\n" +
            "Values that are still at the default of the old version get the default of the new version, renamed values keep their value.")
    @Config.Name(MIGRATE_SRP_CONFIGS)
    @Config.RequiresMcRestart
    @Order(3)
    public boolean migrateSRPConfigs = true;
    public static final String MIGRATE_SRP_CONFIGS = "Migrate SRP Configs";
}
