package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class MobCapTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.infsquidcap.json", () -> SRPMixinsConfigHandler.tweaks.spawning.mobCaps.waterParasiteCap > -1);
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.nexuscap.json", () -> SRPMixinsConfigHandler.tweaks.spawning.mobCaps.nexusCap > -1);
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.simmermancap.json", () -> SRPMixinsConfigHandler.tweaks.spawning.mobCaps.endSimmermenCap > -1);
    }

    @Config.Comment("Requires \"Fix Spawning Entirely\"\n" +
            "Parasite Mob Cap multipliers per phase and dimension (and bloodmoon). \n" +
            "Format: [dim = xxx] [phase><= xxx] [bloodmoon = true/false] [nodes ><= xxx] mobCapMulti\n" +
            "Where all [] entries are optional and are handled with an AND connection if multiple are present.\n" +
            "For phase the operator options are =, !=, <, >, <= and >= \n" +
            "To define a specific area of phases, you can also use the \"phase\" keyword twice\n" +
            "All rules that fit to the current state will be applied as a multiplicator on the current mobCap\n" +
            "If phases are disabled, rules using phases will be ignored. The same happens if bloodmoon is disabled and a rule includes bloodmoons.")
    @Config.Name("Parasite Mob Cap Rules")
    @Order(0)
    public List<String> mobCapRules = new ArrayList<>(Arrays.asList(
            "[dim = 0] [bloodmoon = true] 2",
            "[dim = 111] [bloodmoon = true] 4",
            "[phase < 0] 0",
            "[phase >= 0] [phase <= 10] 1"
    ));

    @Config.Comment("Custom Mob Cap for Nexus Parasites (Dispatcher+Beckon) using SRP Phase Custom Spawner. Nexus Parasites still count to the global SRP Mob Cap. Disable with -1, requires MC restart for full disable")
    @Config.Name("Nexus Mob Cap")
    @Config.RangeInt(min = -1)
    @Order(1)
    public int nexusCap = 15;

    @Config.Comment("After there is this many Water Parasites (including Deep Sea Danger) loaded, no more will spawn from conversion or spawning. Disable with -1, needs restart.\n" +
            "Parasites spawned from conversion have a 1.5x higher cap so the assimilation doesnt always fail directly")
    @Config.Name("Water Parasite Mob Cap")
    @Config.RangeInt(min = -1)
    @Order(2)
    public int waterParasiteCap = 10;

    @Config.Comment("Max amount of Assimilated+Feral Endermen that can spawn via assimilation in the end (Disable with -1, requires MC restart for full disable)")
    @Config.Name("End Simmermen Conversion Cap")
    @Config.RangeInt(min = -1)
    @Order(3)
    public int endSimmermenCap = 40;
}
