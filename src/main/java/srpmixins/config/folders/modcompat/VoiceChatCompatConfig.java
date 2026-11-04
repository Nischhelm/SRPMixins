package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

public class VoiceChatCompatConfig {
    @Config.Comment("Registers a Simple Voice Chat Plugin that makes parasites hear players.")
    @Config.Name("Parasites Hear Players")
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableVoiceChatCompat = true;

    @Config.Comment("If Sound Volume (in db) is higher than this, parasites will hear players")
    @Config.Name("Volume Threshold")
    @Config.RangeDouble(min = -100, max = 0)
    @Config.SlidingOption
    @Order(1)
    public double voiceChatThreshold = -10.;

    @Config.Comment("Parasites farther away than this distance (in blocks) will never hear players")
    @Config.Name("Max Distance")
    @Config.RequiresMcRestart
    @Config.RangeInt(min = 1, max = 100)
    @Config.SlidingOption
    @Order(2)
    public int voiceChatMaxDistance = 50;

    @Config.Comment({
            "If enabled, will write a status message \"They can hear you\" when parasites hear the player through Simple Voice Chat. ",
            "WIP, i kinda want this to be less intrusive"
    })
    @Config.Name("Notify Player")
    @Order(3)
    public boolean voiceChatNotify = true;
}
