package srpmixins.config;

import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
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
import srpmixins.config.folders.DebugConfig;
import srpmixins.config.folders.FixesConfig;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.config.providers.ChunkPhaseConfigProvider;
import srpmixins.config.providers.MoreScentsConfigProvider;
import srpmixins.config.providers.SRPMobConfigProvider;
import srpmixins.rules.ConversionPathways;
import srpmixins.rules.ruleset.*;
import srpmixins.sourcedim.biomes.SourceBiomes;

@BetterConfig(
		modid = Tags.MODID,
		version = Tags.CFG_VERSION,
		bigCategoryComments = false,
		lowerCaseCategories = false,
		removeDeprecatedEntries = true
)
@LoadEarly
@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class SRPMixinsConfigHandler {
	@Config.Comment({
			"Bug fixes for SRP",
			"Every option in here is a fix for something that doesn't work as intended in SRP"
	})
	@Config.Name("Fixes")
	@Order(0)
	public static FixesConfig fixes = new FixesConfig();

	@Config.Comment("Changes to SRP behavior and new features")
	@Config.Name("Tweaks")
	@Order(1)
	public static TweaksConfig tweaks = new TweaksConfig();

	@Config.Comment("Compatibility with other mods")
	@Config.Name("Mod Compat")
	@Order(2)
	public static ModCompatConfig modcompat = new ModCompatConfig();

	@Config.Comment("Debug logging")
	@Config.Name("Debug")
	@Order(3)
	public static DebugConfig debug = new DebugConfig();

	@SuppressWarnings("unused")
	@BetterConfig.AfterRead
	public static <T extends IConfigContext<T>> void migrateConfigs(IConfigCategory<T> category, T context, ArtifactVersion version) {
		ConfigMigrator.handleMigration(category, context, version);
	}

	/**
	 * FermiumBooter classloads this early (classloadEarly), before it reads mixin toggles directly from the cfg file, so a migrated config needs to be written here
	 */
	@SuppressWarnings("unused")
	@LoadEarly.Callback
	public static void afterEarlyLoad() {
		if (ConfigMigrator.migrated) BetterConfigManager.sync(Tags.MODID);
	}

	@Mod.EventBusSubscriber(modid = Tags.MODID)
	private static class EventHandler {

		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if (event.getModID().equals(Tags.MODID)) {
				BetterConfigManager.sync(Tags.MODID);
				SourceBiomes.applyConfig();

				SRPMixinsConfigProvider.reset();
				ChunkPhaseConfigProvider.reset();
				MoreScentsConfigProvider.reset();

				MobCapRuleSet.INSTANCE.reset();
				MinMaxDayPerPhaseRuleSet.INSTANCE.reset();
				VariantDisableRuleSet.INSTANCE.reset();
				DespawnTimerRuleSet.INSTANCE.reset();
				StatIncreaseRuleSet.INSTANCE.reset();
				ConversionPathways.reset();

				if (SRPMixinsConfigHandler.tweaks.mobs.enableMobConfig && !SRPMixinsConfigHandler.tweaks.mobs.mobConfig.isEmpty()) {
					SRPMobConfigProvider.reset();
					SRPAttributes.reset();
					SRPAttributes.init(); // runs SRPMobConfigProvider.init() via mixin
				}
			}
		}
	}
}
