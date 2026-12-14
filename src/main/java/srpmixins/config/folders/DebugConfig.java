package srpmixins.config.folders;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.ConfigHandler;

public class DebugConfig {
    public static final String NAME = "Debug";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    @Config.Comment("Send logs when methods try to find a player to do player phase stuff with and not finding one")
    @Config.Name("Player Phases debug mode")
    @Order(0)
    public boolean playerPhaseDebugMode = false;

    @Config.Comment("Send logs when phase or nodes would get accidentally reset (gets prevented by SRPMixins, but should still be fixed directly)")
    @Config.Name("Phases reset debug mode")
    @Order(1)
    public boolean phaseResetDebugMode = true;

    @Config.Comment("Enable detailed logging for dispatcher storage.")
    @Config.Name(ENABLE_DISPATCHER_STORE_LOGGING)
    @Config.RequiresMcRestart
    @Order(2)
    public boolean dispatcherEnabled = false;
    public static final String ENABLE_DISPATCHER_STORE_LOGGING = "Enable Dispatcher Store Logging";
}
