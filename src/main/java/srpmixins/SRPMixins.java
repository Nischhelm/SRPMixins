package srpmixins;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.dhanantry.scapeandrunparasites.init.SRPItems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.conditions.LootConditionManager;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.relauncher.Side;
import srpmixins.capability.chunkphases.CapabilityEvoPointsHandler;
import srpmixins.compat.AntiqueAtlasCompat;
import srpmixins.compat.CompatUtil;
import srpmixins.compat.LycanitesMobsCompat;
import srpmixins.compat.crafttweaker.CT_BlockInfestationEvent;
import srpmixins.compat.hordes.HordesCompat;
import srpmixins.compat.overlast.PointChangeHandler;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.ConfigHandler;
import srpmixins.config.ConfigProvider;
import srpmixins.config.providers.*;
import srpmixins.handlers.*;
import srpmixins.loot.SRPPhaseLootCondition;
import srpmixins.network.PacketHandler;
import srpmixins.registry.ModBlocks;
import srpmixins.registry.ModEnchantments;
import srpmixins.registry.ModPotions;
import srpmixins.registry.ModSounds;
import srpmixins.rules.ConversionPathways;
import srpmixins.rules.ruleset.*;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.biomes.SourceBiomes;
import srpmixins.sourcedim.biomes.SourceSpawnHandler;
import srpmixins.sourcedim.client.SourceDimAmbience;
import srpmixins.sourcedim.client.SourceDimFog;
import srpmixins.sourcedim.client.SourcePortalColor;
import srpmixins.sourcedim.ruins.LargeFeatures;
import srpmixins.sourcedim.ruins.RuinHandler;
import srpmixins.sourcedim.roots.RootAlert;
import srpmixins.sourcedim.roots.SourceRoots;
import srpmixins.util.SRPVersion;
import srpmixins.util.adaptation.AdaptationHandler;
import srpmixins.util.customphasemechanics.CustomPhaseModes;

@Mod(
        modid = Tags.MODID,
        version = Tags.VERSION,
        name = Tags.NAME,
        dependencies = "required-after:fermiumbooter@[1.7.0,);required-after:betterconfig@[1.3.0,);required-after:srparasites@[1.9.21,)",
        acceptableRemoteVersions = "*"
)
public class SRPMixins {
    public SRPMixins() {
        MinecraftForge.EVENT_BUS.register(ModEnchantments.class);
        MinecraftForge.EVENT_BUS.register(LootPoolProvider.class);
        MinecraftForge.EVENT_BUS.register(ModRegistrationHandler.class);
        MinecraftForge.EVENT_BUS.register(ModBlocks.class);
        MinecraftForge.EVENT_BUS.register(ModSounds.class);
        MinecraftForge.EVENT_BUS.register(SourceBiomes.class);
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            MinecraftForge.EVENT_BUS.register(SourcePortalColor.class);
            MinecraftForge.EVENT_BUS.register(SourceDimFog.class);
            MinecraftForge.EVENT_BUS.register(SourceDimAmbience.class);
        }
        if (!SRPVersion.isLegacy()) return;
        MinecraftForge.EVENT_BUS.register(ModPotions.class);
    }

    public static void logInWorld(World world, String text){
        world.playerEntities.forEach(p -> p.sendMessage(new TextComponentString(text)));
        Tags.LOGGER.info("SRPMIXINS log: {}", text);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SRPMobConfigProvider.registerMobs();
        ConfigProvider.init();
        DespawnTimerRuleSet.INSTANCE = new DespawnTimerRuleSet();
        MinMaxDayPerPhaseRuleSet.INSTANCE = new MinMaxDayPerPhaseRuleSet();
        VariantDisableRuleSet.INSTANCE = new VariantDisableRuleSet();
        StatIncreaseRuleSet.INSTANCE = new StatIncreaseRuleSet();
        registerEventSubscriberIf(StatIncreaseRuleHandler.class, !ConfigHandler.tweaks.mobs.statIncreaseRules.isEmpty());
        registerEventSubscriberIf(SRPArmorBowEvolutionHandler.class, ConfigHandler.tweaks.weapons.addArmorBowEvolution && !ConfigHandler.tweaks.weapons.disableSentientEvolution);
        LootConditionManager.registerCondition(new SRPPhaseLootCondition.Serializer());
        if(ConfigHandler.tweaks.items.useLootTables) LootPoolProvider.setupLootPoolFolders(event.getModConfigurationDirectory());
        registerEventSubscriberIf(AdaptationHandler.class, ConfigHandler.tweaks.adaptation.overhaulAdaptation);

        if(CustomPhaseModes.chunkPhasesConfig() && CompatUtil.cotesia.isLoaded())
            Tags.LOGGER.warn("SRPMixins: Chunk Phases are incompatible with SRP Cotesia and got disabled");
        if(CustomPhaseModes.chunkPhases() && SRPConfigSystems.useEvolution) {
            CapabilityEvoPointsHandler.registerCapability();
            MinecraftForge.EVENT_BUS.register(CapabilityEvoPointsHandler.AttachCapabilityHandler.class);
        }

        registerEventSubscriberIf(TickSRPDataHandler.class, CustomPhaseModes.playerPhases() && ConfigHandler.tweaks.phases.custom.individualTicks);
        registerEventSubscriberIf(CelestialPhaseHandler.class, !SRPVersion.isLegacy() && (CustomPhaseModes.playerPhases() || CustomPhaseModes.chunkPhasesConfig()));

        if (!SRPVersion.isLegacy()) {
            Tags.LOGGER.warn("SRPMixins: SRPMixins is made for SRP 1.9.21, with SRP {} most of its features stay off", Loader.instance().getIndexedModList().get("srparasites").getVersion());
            return;
        }

        PacketHandler.init();

        ConversionPathways.init();
        MobCapRuleSet.INSTANCE = new MobCapRuleSet();

        registerEventSubscriberIf(NexusSpawnSounds.class, ConfigHandler.tweaks.infestation.playsounds);
        registerEventSubscriberIf(ParasiteDropChance.class, !ConfigHandler.tweaks.mobs.dropChanceMultipliers.isEmpty());
        registerEventSubscriberIf(CothNoDropsOnConversion.class, ConfigHandler.fixes.coth.fixCothOnDeath);
        registerEventSubscriberIf(ConversionPathways.class, ConfigHandler.tweaks.spawning.autoFillConversionRules);
        registerEventSubscriberIf(SpawnPotentialsHandler.class, ConfigHandler.fixes.spawning.fixSpawningEntirely);
        registerEventSubscriberIf(WorldMobCapHandler.class, ConfigHandler.fixes.spawning.fixSpawningEntirely);
        registerEventSubscriberIf(XpPerPhaseHandler.class, ConfigHandler.tweaks.phases.points.xpMultis.length > 0); //TODO: maybe a toggle idk
        registerEventSubscriberIf(CamouflageHandler.class, ConfigHandler.fixes.coth.fixCamouflage);
        registerEventSubscriberIf(TendrilSyncHandler.class, ConfigHandler.fixes.various.fixTendrilRegain);
        registerEventSubscriberIf(LazyChunkProjectileHandler.class, ConfigHandler.fixes.various.removeLazyChunkProjectiles);
        registerEventSubscriberIf(FogDensityHandler.class, ConfigHandler.tweaks.parabiome.fixBiomeFog);
        if(Loader.isModLoaded("overlast") && ConfigHandler.modcompat.overlast.overlastHUDPointChanges) PointChangeHandler.init();
        registerEventSubscriberIf(CT_BlockInfestationEvent.CT_EventForwarder.class, Loader.isModLoaded("crafttweaker"));
    }

    private static void registerEventSubscriberIf(Object subscriber, boolean condition){
        if(condition) MinecraftForge.EVENT_BUS.register(subscriber);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if(ConfigHandler.tweaks.weapons.repairableGear) {
            SRPItems.MATERIAL_LIVING.setRepairItem(new ItemStack(SRPItems.infblade));
            SRPItems.ARMOR_LIVING.setRepairItem(new ItemStack(SRPItems.vileshell));
            SRPItems.ARMOR_SENTIENT.setRepairItem(new ItemStack(SRPItems.vileshell));
        }

        //This only runs once on the first startup when ppl enabled mob config
        if (ConfigHandler.tweaks.mobs.enableMobConfig && ConfigHandler.tweaks.mobs.mobConfig.isEmpty())
            SRPMobConfigProvider.initMobConfigs();

        if(ConfigHandler.tweaks.scents.enableMoreScents) {
            if(ConfigHandler.tweaks.scents.levels.isEmpty())
                //This only runs once on the first startup when ppl enabled more scents
                MoreScentsConfigProvider.initMoreScentsConfig();
            MoreScentsConfigProvider.init();
        }

        if(ConfigHandler.tweaks.sourcedim.isEnabled) {
            SRPWorldProvider.DIMENSION_ID = ConfigHandler.tweaks.sourcedim.dimensionId;
            DimensionType.register("The Source", "_srpsource", SRPWorldProvider.DIMENSION_ID, SRPWorldProvider.class, false);
            DimensionManager.registerDimension(SRPWorldProvider.DIMENSION_ID, DimensionType.getById(SRPWorldProvider.DIMENSION_ID));
            RuinHandler.registerLootTables();
            RuinHandler ruinHandler = new RuinHandler();
            MinecraftForge.TERRAIN_GEN_BUS.register(ruinHandler);
            MinecraftForge.EVENT_BUS.register(ruinHandler);
            MinecraftForge.EVENT_BUS.register(new SourceRoots());
            MinecraftForge.EVENT_BUS.register(new RootAlert());
            MinecraftForge.EVENT_BUS.register(new SourceSpawnHandler());
            MinecraftForge.EVENT_BUS.register(new LargeFeatures());
        }

        //This only runs once on the first startup when ppl enabled more phases
        if(ConfigHandler.tweaks.phases.morePhases.enableMorePhases && ConfigHandler.tweaks.phases.morePhases.phases.isEmpty())
            MorePhasesConfigProvider.initMorePhasesConfig();

        if (!SRPVersion.isLegacy()) {
            //Starting phases of new chunk regions, SRPConfigProvider.init does this with SRP 1.9.21
            if(CustomPhaseModes.chunkPhases()) SRPConfigProvider.initEvolutionStartPerDimension();
            return;
        }
        SRPConfigProvider.init();

        if(Loader.isModLoaded("antiqueatlas") && ConfigHandler.modcompat.antiqueatlas.enableAntiqueAtlasCompat && event.getSide() == Side.CLIENT)
            AntiqueAtlasCompat.initTiles();

        if(Loader.isModLoaded("hordes") && ConfigHandler.modcompat.hordes.enableHordesCompat) HordesCompat.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if(ConfigHandler.tweaks.items.useLootTables) LootPoolProvider.getLootPoolsFromConfigOrFile();
        if(ConfigHandler.tweaks.sourcedim.isEnabled) SourceBiomes.copySpawnsFromParasiteBiome();
        SourceBiomes.applyConfig();
        if (!SRPVersion.isLegacy()) return;
        if(CompatUtil.lycanitesmobs.isLoaded())
            LycanitesMobsCompat.reloadLycaniteSpawnerManager();

        SRPConfigProvider.postInit();

        if(ConfigHandler.fixes.spawning.enableWaterSpawns) {
            EntitySpawnPlacementRegistry.setPlacementType(EntityInfSquid.class, EntityLiving.SpawnPlacementType.IN_WATER);
            EntitySpawnPlacementRegistry.setPlacementType(EntityLum.class, EntityLiving.SpawnPlacementType.IN_WATER);
        }
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        if (!SRPVersion.isLegacy()) return;
        FogDensityHandler.clear();
    }
}
