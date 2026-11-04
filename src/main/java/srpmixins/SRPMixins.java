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
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.relauncher.Side;
import srpmixins.capability.adaptation.CapabilityAdaptationHandler;
import srpmixins.capability.chunkphases.CapabilityEvoPointsHandler;
import srpmixins.compat.AntiqueAtlasCompat;
import srpmixins.compat.CompatUtil;
import srpmixins.compat.LycanitesMobsCompat;
import srpmixins.compat.crafttweaker.CT_BlockInfestationEvent;
import srpmixins.compat.hordes.HordesCompat;
import srpmixins.compat.overlast.PointChangeHandler;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.config.SRPMixinsConfigProvider;
import srpmixins.config.providers.*;
import srpmixins.handlers.*;
import srpmixins.loot.SRPPhaseLootCondition;
import srpmixins.network.PacketHandler;
import srpmixins.rules.ConversionPathways;
import srpmixins.rules.ruleset.*;
import srpmixins.sourcedim.SRPWorldProvider;
import srpmixins.sourcedim.biomes.SourceBiomes;
import srpmixins.sourcedim.biomes.SourceSpawnHandler;
import srpmixins.sourcedim.ruins.LargeFeatures;
import srpmixins.sourcedim.ruins.RuinHandler;
import srpmixins.sourcedim.roots.RootAlert;
import srpmixins.sourcedim.roots.SourceRoots;
import srpmixins.util.customphasemechanics.CustomPhaseModes;

@Mod(
        modid = Tags.MODID,
        version = Tags.VERSION,
        name = Tags.NAME,
        dependencies = "required-after:fermiumbooter@[1.3.2,);required-after:betterconfig@[1.3.0,);required-after:srparasites@[1.9.21]",
        acceptableRemoteVersions = "*"
)
public class SRPMixins {
    public static boolean completedLoading = false;

    public static void logInWorld(World world, String text){
        world.playerEntities.forEach(p -> p.sendMessage(new TextComponentString(text)));
        Tags.LOGGER.info("SRPMIXINS log: {}", text);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {

        PacketHandler.init();

        SRPMobConfigProvider.registerMobs();

        SRPMixinsConfigProvider.init();
        ConversionPathways.init();
        MobCapRuleSet.INSTANCE = new MobCapRuleSet();
        MinMaxDayPerPhaseRuleSet.INSTANCE = new MinMaxDayPerPhaseRuleSet();
        VariantDisableRuleSet.INSTANCE = new VariantDisableRuleSet();
        DespawnTimerRuleSet.INSTANCE = new DespawnTimerRuleSet();
        StatIncreaseRuleSet.INSTANCE = new StatIncreaseRuleSet();
        ChunkPhaseConfigProvider.init();

        if(CustomPhaseModes.chunkPhasesConfig() && CompatUtil.cotesia.isLoaded())
            Tags.LOGGER.warn("SRPMixins: Chunk Phases are incompatible with SRP Cotesia and got disabled");
        if(CustomPhaseModes.chunkPhases() && SRPConfigSystems.useEvolution) {
            CapabilityEvoPointsHandler.registerCapability();
            MinecraftForge.EVENT_BUS.register(CapabilityEvoPointsHandler.AttachCapabilityHandler.class);
        }

        if(SRPMixinsConfigHandler.tweaks.adaptation.overhaulAdaptation) {
            CapabilityAdaptationHandler.registerCapability();
            MinecraftForge.EVENT_BUS.register(CapabilityAdaptationHandler.EventHandler.class);
        }

        registerEventSubscriberIf(NexusSpawnSounds.class, SRPMixinsConfigHandler.tweaks.infestation.playsounds);
        registerEventSubscriberIf(ParasiteDropChance.class, !SRPMixinsConfigHandler.tweaks.mobs.dropChanceMultipliers.isEmpty());
        registerEventSubscriberIf(CothNoDropsOnConversion.class, SRPMixinsConfigHandler.fixes.coth.fixCothOnDeath);
        registerEventSubscriberIf(SRPArmorBowEvolutionHandler.class, SRPMixinsConfigHandler.tweaks.weapons.addArmorBowEvolution && !SRPMixinsConfigHandler.tweaks.weapons.disableSentientEvolution);
        registerEventSubscriberIf(ConversionPathways.class, SRPMixinsConfigHandler.tweaks.spawning.autoFillConversionRules);
        registerEventSubscriberIf(SpawnPotentialsHandler.class, SRPMixinsConfigHandler.fixes.spawning.fixSpawningEntirely);
        registerEventSubscriberIf(WorldMobCapHandler.class, SRPMixinsConfigHandler.fixes.spawning.fixSpawningEntirely);
        registerEventSubscriberIf(XpPerPhaseHandler.class, SRPMixinsConfigHandler.tweaks.phases.points.xpMultis.length > 0); //TODO: maybe a toggle idk
        registerEventSubscriberIf(StatIncreaseRuleHandler.class, !SRPMixinsConfigHandler.tweaks.mobs.statIncreaseRules.isEmpty());
        registerEventSubscriberIf(CamouflageHandler.class, SRPMixinsConfigHandler.fixes.coth.fixCamouflage);
        registerEventSubscriberIf(TendrilSyncHandler.class, SRPMixinsConfigHandler.fixes.various.fixTendrilRegain);
        registerEventSubscriberIf(TickSRPDataHandler.class, CustomPhaseModes.playerPhases() && SRPMixinsConfigHandler.tweaks.phases.custom.individualTicks);
        registerEventSubscriberIf(FogDensityHandler.class, SRPMixinsConfigHandler.tweaks.parabiome.fixBiomeFog);
        if(Loader.isModLoaded("overlast") && SRPMixinsConfigHandler.modcompat.overlastHUDPointChanges) PointChangeHandler.init();
        registerEventSubscriberIf(CT_BlockInfestationEvent.CT_EventForwarder.class, Loader.isModLoaded("crafttweaker"));

        LootConditionManager.registerCondition(new SRPPhaseLootCondition.Serializer());
        if(SRPMixinsConfigHandler.tweaks.items.useLootTables) LootPoolProvider.setupLootPoolFolders(event.getModConfigurationDirectory());
    }

    private static void registerEventSubscriberIf(Object subscriber, boolean condition){
        if(condition) MinecraftForge.EVENT_BUS.register(subscriber);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        SRPConfigProvider.init();

        if(SRPMixinsConfigHandler.tweaks.sourcedim.isEnabled) {
            SRPWorldProvider.DIMENSION_ID = SRPMixinsConfigHandler.tweaks.sourcedim.dimensionId;
            DimensionType.register("The Source", "_srpsource", SRPWorldProvider.DIMENSION_ID, SRPWorldProvider.class, false);
            DimensionManager.registerDimension(SRPWorldProvider.DIMENSION_ID, DimensionType.getById(SRPWorldProvider.DIMENSION_ID));
            RuinHandler ruinHandler = new RuinHandler();
            MinecraftForge.TERRAIN_GEN_BUS.register(ruinHandler);
            MinecraftForge.EVENT_BUS.register(ruinHandler);
            MinecraftForge.EVENT_BUS.register(new SourceRoots());
            MinecraftForge.EVENT_BUS.register(new RootAlert());
            MinecraftForge.EVENT_BUS.register(new SourceSpawnHandler());
            MinecraftForge.EVENT_BUS.register(new LargeFeatures());
        }

        //These only run once on the first startup when ppl enabled more phases or mob config
        if(SRPMixinsConfigHandler.tweaks.phases.morePhases.enableMorePhases && SRPMixinsConfigHandler.tweaks.phases.morePhases.phases.isEmpty())
            MorePhasesConfigProvider.initMorePhasesConfig();
        if (SRPMixinsConfigHandler.tweaks.mobs.enableMobConfig && SRPMixinsConfigHandler.tweaks.mobs.mobConfig.isEmpty())
            SRPMobConfigProvider.initMobConfigs();

        if(SRPMixinsConfigHandler.tweaks.scents.enableMoreScents) {
            if(SRPMixinsConfigHandler.tweaks.scents.levels.isEmpty())
                //This only runs once on the first startup when ppl enabled more scents
                MoreScentsConfigProvider.initMoreScentsConfig();
            MoreScentsConfigProvider.init();
        }

        if(Loader.isModLoaded("antiqueatlas") && SRPMixinsConfigHandler.modcompat.enableAntiqueAtlasCompat && event.getSide() == Side.CLIENT)
            AntiqueAtlasCompat.initTiles();

        if(Loader.isModLoaded("hordes") && SRPMixinsConfigHandler.modcompat.enableHordesCompat) HordesCompat.init();

        if(SRPMixinsConfigHandler.tweaks.weapons.repairableGear) {
            SRPItems.MATERIAL_LIVING.setRepairItem(new ItemStack(SRPItems.infblade));
            SRPItems.ARMOR_LIVING.setRepairItem(new ItemStack(SRPItems.vileshell));
            SRPItems.ARMOR_SENTIENT.setRepairItem(new ItemStack(SRPItems.vileshell));
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        SourceBiomes.copySpawnsFromParasiteBiome();
        SourceBiomes.applyConfig();
        if(CompatUtil.lycanitesmobs.isLoaded())
            LycanitesMobsCompat.reloadLycaniteSpawnerManager();

        SRPConfigProvider.postInit();
        if(SRPMixinsConfigHandler.tweaks.items.useLootTables) LootPoolProvider.getLootPoolsFromConfigOrFile();

        completedLoading = true;

        if(SRPMixinsConfigHandler.fixes.spawning.enableWaterSpawns) {
            EntitySpawnPlacementRegistry.setPlacementType(EntityInfSquid.class, EntityLiving.SpawnPlacementType.IN_WATER);
            EntitySpawnPlacementRegistry.setPlacementType(EntityLum.class, EntityLiving.SpawnPlacementType.IN_WATER);
        }
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        FogDensityHandler.clear();
    }
}
