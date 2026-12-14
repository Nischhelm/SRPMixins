package srpmixins.config.folders;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.AdaptationTweaks;
import srpmixins.config.folders.tweaks.BiomePurifierTweaks;
import srpmixins.config.folders.tweaks.CothTweaks;
import srpmixins.config.folders.tweaks.EnchantmentConfig;
import srpmixins.config.folders.tweaks.InfestationTweaks;
import srpmixins.config.folders.tweaks.ItemTweaks;
import srpmixins.config.folders.tweaks.LureTweaks;
import srpmixins.config.folders.tweaks.MobTweaks;
import srpmixins.config.folders.tweaks.MoreScentsConfig;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.config.folders.tweaks.PhaseTweaks;
import srpmixins.config.folders.tweaks.PotionTweaks;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.config.folders.tweaks.VariousTweaks;
import srpmixins.config.folders.tweaks.WeaponTweaks;

public class TweaksConfig {
    public static final String NAME = "Tweaks";
    public static final String DIR = ConfigHandler.ROOT + "." + NAME;

    @Config.Comment("Evolution phase tweaks")
    @Config.Name(PhaseTweaks.NAME)
    @Order(0)
    public PhaseTweaks phases = new PhaseTweaks();

    @Config.Comment(MoreScentsConfig.CATEGORY_COMMENT)
    @Config.Name(MoreScentsConfig.NAME)
    @Order(1)
    public MoreScentsConfig scents = new MoreScentsConfig();

    @Config.Comment("Living/Sentient Armor and parasite adaptation tweaks")
    @Config.Name(AdaptationTweaks.NAME)
    @Order(2)
    public AdaptationTweaks adaptation = new AdaptationTweaks();

    @Config.Comment("Call of the Hive, assimilation and feralisation tweaks")
    @Config.Name(CothTweaks.NAME)
    @Order(3)
    public CothTweaks coth = new CothTweaks();

    @Config.Comment("Parasite stat, behavior and drop tweaks")
    @Config.Name(MobTweaks.NAME)
    @Order(4)
    public MobTweaks mobs = new MobTweaks();

    @Config.Comment("Parasite spawning, conversion and despawning tweaks")
    @Config.Name(SpawningTweaks.NAME)
    @Order(5)
    public SpawningTweaks spawning = new SpawningTweaks();

    @Config.Comment("Beckon infestation, deterrent and nexus tweaks")
    @Config.Name(InfestationTweaks.NAME)
    @Order(6)
    public InfestationTweaks infestation = new InfestationTweaks();

    @Config.Comment("Parasite biome tweaks")
    @Config.Name(ParaBiomeTweaks.NAME)
    @Order(7)
    public ParaBiomeTweaks parabiome = new ParaBiomeTweaks();

    @Config.Comment("Biome Purifier tweaks")
    @Config.Name(BiomePurifierTweaks.NAME)
    @Order(8)
    public BiomePurifierTweaks biomePurifier = new BiomePurifierTweaks();

    @Config.Comment("Lure and carcass tweaks")
    @Config.Name(LureTweaks.NAME)
    @Order(9)
    public LureTweaks lures = new LureTweaks();

    @Config.Comment("Living and Sentient weapon, armor and bow tweaks")
    @Config.Name(WeaponTweaks.NAME)
    @Order(10)
    public WeaponTweaks weapons = new WeaponTweaks();

    @Config.Comment("Parasite Piercer and Parasite Slicer enchantments")
    @Config.Name(EnchantmentConfig.NAME)
    @Order(11)
    public EnchantmentConfig enchantments = new EnchantmentConfig();

    @Config.Comment("SRP potion effect tweaks")
    @Config.Name(PotionTweaks.NAME)
    @Order(12)
    public PotionTweaks potions = new PotionTweaks();

    @Config.Comment("Item, block and loot tweaks")
    @Config.Name(ItemTweaks.NAME)
    @Order(13)
    public ItemTweaks items = new ItemTweaks();

    @Config.Comment("Various tweaks")
    @Config.Name(VariousTweaks.NAME)
    @Order(14)
    public VariousTweaks various = new VariousTweaks();

    @Config.Comment("Source dimension WIP")
    @Config.Name(SourceDimConfig.NAME)
    @Order(15)
    public SourceDimConfig sourcedim = new SourceDimConfig();
}
