package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.util.SRPVersions;

public class HordesCompatConfig {
    public static final String NAME = "The Hordes";
    public static final String DIR = ModCompatConfig.DIR + "." + NAME;

    @Config.Comment("Registers \"srparasites:phase\", \"srparasites:kills\" and \"srparasites:nodes\" value getters and more importantly  \"srpmixins:phase\", \"srpmixins:kills\" and \"srpmixins:nodes\" conditions for The Hordes mod.\n" +
            "Note: i prefixed the conditions with srpmixins modid to not compete with Hordes unreleased SRP compat conditions srparasites:phase and srparasites:kills which work slightly differently and don't have srpmixins custom phase compat.")
    @Config.Name(REGISTER_CONDITIONS_VALUEGETTERS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean enableHordesCompat = true;
    public static final String REGISTER_CONDITIONS_VALUEGETTERS = "Register Conditions & ValueGetters";
}
