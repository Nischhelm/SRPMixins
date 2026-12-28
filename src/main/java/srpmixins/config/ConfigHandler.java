package srpmixins.config;

import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.BetterConfig;
import meldexun.betterconfig.api.BetterConfigManager;
import meldexun.betterconfig.api.LoadEarly;
import meldexun.betterconfig.api.Order;
import meldexun.betterconfig.api.tree.IConfigCategory;
import meldexun.betterconfig.api.tree.IConfigContext;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import srpmixins.Tags;
import srpmixins.compat.overlast.OverLastCompat;
import srpmixins.config.folders.ArchivedConfig;
import srpmixins.config.folders.DebugConfig;
import srpmixins.config.folders.FixesConfig;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.config.providers.MoreScentsConfigProvider;
import srpmixins.config.providers.SRPMobConfigProvider;
import srpmixins.rules.ConversionPathways;
import srpmixins.rules.ruleset.*;
import srpmixins.sourcedim.biomes.SourceBiomes;
import srpmixins.util.SRPVersion;

@BetterConfig(
		modid = Tags.MODID,
		version = Tags.CFG_VERSION,
		bigCategoryComments = false,
		lowerCaseCategories = false
)
@LoadEarly
@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class ConfigHandler {

	static {
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.json");

		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.customphases.json", () -> ConfigHandler.tweaks.phases.custom.isEnabled());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.noinfestationoverhaul.json", () -> !ConfigHandler.tweaks.infestation.infestationOverhaul || !SRPVersion.isLegacy());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.nobiomespreadoverhaul.json", () -> !ConfigHandler.fixes.parabiome.biomeSpreadOverhaul || !SRPVersion.isLegacy());
		//VariantMixin also stops SRP from applying its own variant stats, so it's needed whenever Stat Increase Rules are used too (otherwise those stats get applied twice)
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.variantrules.json", () -> !ConfigHandler.tweaks.spawning.variantDisableRules.isEmpty() || !ConfigHandler.tweaks.mobs.statIncreaseRules.isEmpty());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.summoningoverhaul.json", () -> !ConfigHandler.tweaks.spawning.summoningOverhaul.isEmpty());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.minferalisations.json", () -> !ConfigHandler.tweaks.coth.minFeralisations.isEmpty());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.nodedistanceperdim.json", () -> !ConfigHandler.tweaks.parabiome.minNodeDistancePerDim.isEmpty());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.blockbreakblacklist.json", () -> !ConfigHandler.tweaks.items.blockBreakBlacklist.isEmpty());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.foodstealblacklist.json", () -> !ConfigHandler.tweaks.items.foodBlacklist.isEmpty());

		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.antiqueatlas.json", () -> FermiumRegistryAPI.isModPresent("antiqueatlas"));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.bloodmoon.json", () -> FermiumRegistryAPI.isModPresent("bloodmoon"));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.hordes.json", () -> FermiumRegistryAPI.isModPresent("hordes"));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.incontrol.json", () -> FermiumRegistryAPI.isModPresent("incontrol"));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.overlast.json", () -> FermiumRegistryAPI.isModPresent("overlast"));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.overlast_customphases.json", () -> OverLastCompat.shouldEnqueueOverLastMixins(OverLastCompat.OverLastVersion.FULL));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.overlastlite_customphases.json", () -> OverLastCompat.shouldEnqueueOverLastMixins(OverLastCompat.OverLastVersion.LITE));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srpextra.json", () -> FermiumRegistryAPI.isModPresent("srpextra"));
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srpextra_customphases.json", () -> FermiumRegistryAPI.isModPresent("srpextra") && ConfigHandler.tweaks.phases.custom.isEnabled());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.deepseadanger_customphases.json", () -> FermiumRegistryAPI.isModPresent("srpdeepseadanger") && ConfigHandler.tweaks.phases.custom.isEnabled());
		FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.swparasites.json", () -> FermiumRegistryAPI.isModPresent("swparasites"));
	}

	@Config.Ignore
	public static final String ROOT = "general";

	@Config.Comment({
			"Bug fixes for SRP",
			"Every option in here is a fix for something that doesn't work as intended in SRP"
	})
	@Config.Name(FixesConfig.NAME)
	@Order(0)
	public static FixesConfig fixes = new FixesConfig();

	@Config.Comment("Changes to SRP behavior and new features")
	@Config.Name(TweaksConfig.NAME)
	@Order(1)
	public static TweaksConfig tweaks = new TweaksConfig();

	@Config.Comment("Compatibility with other mods")
	@Config.Name(ModCompatConfig.NAME)
	@Order(2)
	public static ModCompatConfig modcompat = new ModCompatConfig();

	@Config.Comment("Debug logging")
	@Config.Name(DebugConfig.NAME)
	@Order(3)
	public static DebugConfig debug = new DebugConfig();

	@Config.Comment({
			"Options that do nothing with the installed SRP version, with their configured values.",
			"They automatically move back to their normal category when switching to an SRP version that uses them.",
			"Don't change them in here."
	})
	@Config.Name(ConfigArchive.NAME)
	@Order(4)
	public static ArchivedConfig archived = new ArchivedConfig();

	@SuppressWarnings("unused")
	@BetterConfig.AfterRead
	public static <T extends IConfigContext<T>> void migrateConfigs(IConfigCategory<T> category, T context, ArtifactVersion version) {
		ConfigArchive.restore(category, context);
		ConfigMigrator.handleMigration(category, context, version);
	}

	/** Saves right away, as the mixin toggles are read from the file */
	@SuppressWarnings("unused")
	@LoadEarly.Callback
	public static void afterLoad() {
		ConfigArchive.archive();
		BetterConfigManager.sync(Tags.MODID);
	}

	@Mod.EventBusSubscriber(modid = Tags.MODID)
	private static class EventHandler {

		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if (event.getModID().equals(Tags.MODID)) {
				BetterConfigManager.sync(Tags.MODID);
				ConfigProvider.reset();
				DespawnTimerRuleSet.INSTANCE.reset();
				MinMaxDayPerPhaseRuleSet.INSTANCE.reset();
				VariantDisableRuleSet.INSTANCE.reset();
				StatIncreaseRuleSet.INSTANCE.reset();
				if (ConfigHandler.tweaks.mobs.enableMobConfig && !ConfigHandler.tweaks.mobs.mobConfig.isEmpty()) {
					SRPMobConfigProvider.reset();
					SRPAttributes.reset();
					SRPAttributes.init(); // runs SRPMobConfigProvider.init() via mixin
				}
				MoreScentsConfigProvider.reset();
				SourceBiomes.applyConfig();
				if (!SRPVersion.isLegacy()) return;

				MobCapRuleSet.INSTANCE.reset();
				ConversionPathways.reset();

			}
		}
	}
}
