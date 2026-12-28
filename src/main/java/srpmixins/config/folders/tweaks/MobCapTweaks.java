package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.util.SRPVersions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MobCapTweaks {
    public static final String NAME = "Mob Caps";
    public static final String DIR = SpawningTweaks.DIR + "." + NAME;

    @Config.Comment("Requires \"Fix Spawning Entirely\"\n" +
            "Parasite Mob Cap multipliers per phase and dimension (and bloodmoon). \n" +
            "Format: [dim = xxx] [phase><= xxx] [bloodmoon = true/false] [nodes ><= xxx] mobCapMulti\n" +
            "Where all [] entries are optional and are handled with an AND connection if multiple are present.\n" +
            "For phase the operator options are =, !=, <, >, <= and >= \n" +
            "To define a specific area of phases, you can also use the \"phase\" keyword twice\n" +
            "All rules that fit to the current state will be applied as a multiplicator on the current mobCap\n" +
            "If phases are disabled, rules using phases will be ignored. The same happens if bloodmoon is disabled and a rule includes bloodmoons.")
    @Config.Name("Parasite Mob Cap Rules")
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public List<String> mobCapRules = new ArrayList<>(Arrays.asList(
            "[dim = 0] [bloodmoon = true] 2",
            "[dim = 111] [bloodmoon = true] 4",
            "[phase < 0] 0",
            "[phase >= 0] [phase <= 10] 1"
    ));

    @Config.Comment("Custom Mob Cap for Nexus Parasites (Dispatcher+Beckon) using SRP Phase Custom Spawner. Nexus Parasites still count to the global SRP Mob Cap. Disable with -1, requires MC restart for full disable")
    @Config.Name(NEXUS_MOB_CAP)
    @Config.RangeInt(min = -1)
    @Order(1)
    public int nexusCap = 15;
    public static final String NEXUS_MOB_CAP = "Nexus Mob Cap";

    @Config.Comment("After there is this many Water Parasites (including Deep Sea Danger) loaded, no more will spawn from conversion or spawning. Disable with -1, needs restart.\n" +
            "Parasites spawned from conversion have a 1.5x higher cap so the assimilation doesnt always fail directly.\n" +
            "With SRP 1.10+ this only caps conversion, natural spawns use SRPs own \"Mob Water Cap\"")
    @Config.Name(WATER_PARASITE_MOB_CAP)
    @Config.RangeInt(min = -1)
    @Order(2)
    public int waterParasiteCap = 10;
    public static final String WATER_PARASITE_MOB_CAP = "Water Parasite Mob Cap";

    @Config.Comment("Max amount of Assimilated+Feral Endermen that can spawn via assimilation in the end (Disable with -1, requires MC restart for full disable)")
    @Config.Name(END_SIMMERMEN_CONVERSION_CAP)
    @Config.RangeInt(min = -1)
    @Order(3)
    public int endSimmermenCap = 40;
    public static final String END_SIMMERMEN_CONVERSION_CAP = "End Simmermen Conversion Cap";
}
