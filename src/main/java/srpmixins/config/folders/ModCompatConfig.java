package srpmixins.config.folders;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.modcompat.*;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class ModCompatConfig {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.deepseadanger_customphases.json", () -> FermiumRegistryAPI.isModPresent("srpdeepseadanger") && ConfigHandler.tweaks.phases.custom.isEnabled());
    }

    @Config.Comment("OverLast and OverLast Lite compat")
    @Config.Name("OverLast")
    @Order(0)
    public OverLastCompatConfig overlast = new OverLastCompatConfig();

    @Config.Comment("Scape and Spartan: Parasites compat")
    @Config.Name("Scape and Spartan Parasites")
    @Order(1)
    public SWParasitesCompatConfig swparasites = new SWParasitesCompatConfig();

    @Config.Comment("In Control compat")
    @Config.Name("In Control")
    @Order(2)
    public InControlCompatConfig incontrol = new InControlCompatConfig();

    @Config.Comment("Antique Atlas compat")
    @Config.Name("Antique Atlas")
    @Order(3)
    public AntiqueAtlasCompatConfig antiqueatlas = new AntiqueAtlasCompatConfig();

    @Config.Comment("The Hordes compat")
    @Config.Name("The Hordes")
    @Order(4)
    public HordesCompatConfig hordes = new HordesCompatConfig();

    @Config.Comment("SRPExtra compat")
    @Config.Name("SRPExtra")
    @Order(5)
    public SRPExtraCompatConfig srpextra = new SRPExtraCompatConfig();

    @Config.Comment("Simple Voice Chat compat")
    @Config.Name("Simple Voice Chat")
    @Order(6)
    public VoiceChatCompatConfig voicechat = new VoiceChatCompatConfig();
}
