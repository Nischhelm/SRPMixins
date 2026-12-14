package srpmixins.config.folders;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.modcompat.*;

public class ModCompatConfig {
    public static final String NAME = "Mod Compat";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    @Config.Comment("OverLast and OverLast Lite compat")
    @Config.Name(OverLastCompatConfig.NAME)
    @Order(0)
    public OverLastCompatConfig overlast = new OverLastCompatConfig();

    @Config.Comment("Scape and Spartan: Parasites compat")
    @Config.Name(SWParasitesCompatConfig.NAME)
    @Order(1)
    public SWParasitesCompatConfig swparasites = new SWParasitesCompatConfig();

    @Config.Comment("In Control compat")
    @Config.Name(InControlCompatConfig.NAME)
    @Order(2)
    public InControlCompatConfig incontrol = new InControlCompatConfig();

    @Config.Comment("Antique Atlas compat")
    @Config.Name(AntiqueAtlasCompatConfig.NAME)
    @Order(3)
    public AntiqueAtlasCompatConfig antiqueatlas = new AntiqueAtlasCompatConfig();

    @Config.Comment("The Hordes compat")
    @Config.Name(HordesCompatConfig.NAME)
    @Order(4)
    public HordesCompatConfig hordes = new HordesCompatConfig();

    @Config.Comment("SRPExtra compat")
    @Config.Name(SRPExtraCompatConfig.NAME)
    @Order(5)
    public SRPExtraCompatConfig srpextra = new SRPExtraCompatConfig();

    @Config.Comment("Simple Voice Chat compat")
    @Config.Name("Simple Voice Chat")
    @Order(6)
    public VoiceChatCompatConfig voicechat = new VoiceChatCompatConfig();
}
