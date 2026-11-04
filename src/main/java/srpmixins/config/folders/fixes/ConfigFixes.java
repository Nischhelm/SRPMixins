package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

import java.util.List;

@MixinConfig(name = Tags.MODID)
public class ConfigFixes {
    @Config.Comment("SRP parses its config list every single time instead of caching the result. For performance this stores the results instead.")
    @Config.Name("Fix Config List Parsing")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.configlistfix.json", defaultValue = true)
    @Order(0)
    public boolean fixConfigListParse = true;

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
    @Config.Name("Use Forgotten Configs")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.forgottenconfigs.json", defaultValue = true)
    @Order(1)
    public boolean useForgottenConfigs = true;

    @Config.Comment("SRP always uses the same method to treat its various config blacklists. In the case of an empty whitelist (list empty & treatAsWhitelist = true) the list is incorrectly treated as an empty BLACKlist, so instead of \"deny all\" its treated as \"allow all\". This fixes it.")
    @Config.Name("Fix Empty Whitelists read as Blacklists")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.emptywhitelistfix.json", defaultValue = true)
    @Order(2)
    public boolean fixEmptyWhitelist = true;
}
