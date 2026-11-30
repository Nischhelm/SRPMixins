package srpmixins.config.folders.fixes;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class InfestationFixes {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.beckoninfestationlimit.json", () -> !ConfigHandler.tweaks.infestation.infestationOverhaul && ConfigHandler.fixes.infestation.fixInfestedBlockLimit);
    }

    @Config.Comment("Fix beckons reverting all the infested blocks around them on stage increase if evolution is disabled.\n" +
            "This also fixes dying higher stage beckons reverting infested blocks (if evolution is disabled) ignoring the SRP config \"Reinforcement System Block Revert Stage\" value, which would only allow reversion if the infested blocks were made by beckons with stage lower or equal to the config value.")
    @Config.Name("Fix Infested Block Reversion")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.beckoninfestationfix.json", defaultValue = true)
    @Order(0)
    public boolean fixInfestedBlockReversion = true;

    @Config.Comment("SRP only uses the Beckon Stage III Infestation Limits (in SRParasitesMobs.cfg) instead of limiting the infestation spread by beckon stage, essentially ignoring the stage I and stage II config values. This fixes it.")
    @Config.Name("Fix Block Infestation Limit")
    @Order(1)
    public boolean fixInfestedBlockLimit = true;

    @Config.Comment("When Beckons stand inside infested grass, they will not be able to propagate their new stage (after upgrade) to the infested blocks around them, making some infestation mechanics not work properly in those cases. This fixes it.")
    @Config.Name("Fix Block Infestation Beckon Upgrade")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.aiblockinfestfix.json", defaultValue = true)
    @Order(2)
    public boolean fixKyphosisInfestation = true;

    @Config.Comment("If Dispatcher Nidus blocks are removed by unusual ways, the tile entity stays behind and will keep spawning a new dispatcher every second, or increase points massively if there already is a dispatcher nearby. This fix removes the tile entity correctly.")
    @Config.Name("Fix Infinite Dispatchers")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.infinitedispatcherfix.json", defaultValue = true)
    @Order(3)
    public boolean fixInfiniteDispatchers = true;

    @Config.Comment("Stationary parasites like Beckons and Dispatchers try to walk to nearby light sources to break them. With their default movement speed of 0 this does nothing, but if they gain movement speed they start walking. This fix stops them from trying to move.")
    @Config.Name("Fix Stationary Parasites Walking To Lights")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.stationarylightbreakingnomove.json", defaultValue = true)
    @Order(4)
    public boolean fixStationaryWalkingToLights = true;
}
