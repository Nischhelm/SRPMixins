package srpmixins.config.folders;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.AdaptationFixes;
import srpmixins.config.folders.fixes.ClientFixes;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.config.folders.fixes.DamageFixes;
import srpmixins.config.folders.fixes.InfestationFixes;
import srpmixins.config.folders.fixes.LureFixes;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.config.folders.fixes.PhaseFixes;
import srpmixins.config.folders.fixes.PotionFixes;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.config.folders.fixes.WeaponFixes;

public class FixesConfig {
    public static final String NAME = "Fixes";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    @Config.Comment("Living/Sentient Armor and parasite adaptation fixes")
    @Config.Name(AdaptationFixes.NAME)
    @Order(0)
    public AdaptationFixes adaptation = new AdaptationFixes();

    @Config.Comment("Call of the Hive, assimilation and feralisation fixes")
    @Config.Name(CothFixes.NAME)
    @Order(1)
    public CothFixes coth = new CothFixes();

    @Config.Comment("Parasite damage fixes")
    @Config.Name(DamageFixes.NAME)
    @Order(2)
    public DamageFixes damage = new DamageFixes();

    @Config.Comment("Beckon infestation, deterrent and nexus fixes")
    @Config.Name(InfestationFixes.NAME)
    @Order(3)
    public InfestationFixes infestation = new InfestationFixes();

    @Config.Comment("Evolution phase and point fixes")
    @Config.Name(PhaseFixes.NAME)
    @Order(4)
    public PhaseFixes phases = new PhaseFixes();

    @Config.Comment("Parasite spawning fixes")
    @Config.Name(SpawningFixes.NAME)
    @Order(5)
    public SpawningFixes spawning = new SpawningFixes();

    @Config.Comment("Lure and carcass fixes")
    @Config.Name(LureFixes.NAME)
    @Order(6)
    public LureFixes lures = new LureFixes();

    @Config.Comment("Parasite biome spreading and performance fixes")
    @Config.Name(ParaBiomeFixes.NAME)
    @Order(7)
    public ParaBiomeFixes parabiome = new ParaBiomeFixes();

    @Config.Comment("SRP potion effect fixes")
    @Config.Name(PotionFixes.NAME)
    @Order(8)
    public PotionFixes potions = new PotionFixes();

    @Config.Comment("Living and Sentient weapon fixes")
    @Config.Name(WeaponFixes.NAME)
    @Order(9)
    public WeaponFixes weapons = new WeaponFixes();

    @Config.Comment("Fixes for how SRP reads its own configs")
    @Config.Name(ConfigFixes.NAME)
    @Order(10)
    public ConfigFixes configs = new ConfigFixes();

    @Config.Comment("Clientside, rendering and sound fixes")
    @Config.Name(ClientFixes.NAME)
    @Order(11)
    public ClientFixes client = new ClientFixes();

    @Config.Comment("Various fixes")
    @Config.Name(VariousFixes.NAME)
    @Order(12)
    public VariousFixes various = new VariousFixes();
}
