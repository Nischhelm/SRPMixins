package srpmixins;

import fermiumbooter.FermiumRegistryAPI;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import srpmixins.compat.overlast.OverLastCompat;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.Map;

@IFMLLoadingPlugin.MCVersion("1.12.2")
public class SRPMixinsPlugin implements IFMLLoadingPlugin {

	public SRPMixinsPlugin() {
		MixinBootstrap.init();

		//Temporary
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.scentperformance.json"); //TODO: overhaul scents and make toggles

		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.weaponatkspeed.json");

		//Blacklists with no toggle
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.biomespawnblacklist.json"); //Empty whitelist doesn't really make sense here, so no toggle
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.deterrentlowphasedmg.json"); //ability for empty whitelist doesn't allow disabling

		//Has no toggle, doesn't really need one
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.infestedgrassrarity.json");
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.simmermantp.json");

		//List disables
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.minmaxphasedays.json", () -> !SRPMixinsConfigHandler.tweaks.phases.points.minMaxDaysPerPhase.isEmpty());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.conversionpathways.json", () -> !SRPMixinsConfigHandler.tweaks.spawning.conversionRules.isEmpty());
		//VariantMixin also stops SRP from applying its own variant stats, so it's needed whenever Stat Increase Rules are used too (otherwise those stats get applied twice)
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.variantrules.json", () -> !SRPMixinsConfigHandler.tweaks.spawning.variantDisableRules.isEmpty() || !SRPMixinsConfigHandler.tweaks.mobs.statIncreaseRules.isEmpty());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.despawntimer.json", () -> !SRPMixinsConfigHandler.tweaks.spawning.despawnTimerRules.isEmpty());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.blockbreakblacklist.json", () -> !SRPMixinsConfigHandler.tweaks.items.blockBreakBlacklist.isEmpty());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.foodstealblacklist.json", () -> !SRPMixinsConfigHandler.tweaks.items.foodBlacklist.isEmpty());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.minferalisations.json", () -> !SRPMixinsConfigHandler.tweaks.coth.minFeralisations.isEmpty());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.nodecompassfix.json", () -> SRPMixinsConfigHandler.tweaks.items.nodeCompassMaxDist.length != 0);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.summoningoverhaul.json", () -> !SRPMixinsConfigHandler.tweaks.spawning.summoningOverhaul.isEmpty());

		//Int disables
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.adapteddespawnlock.json", () -> SRPMixinsConfigHandler.tweaks.phases.points.adaptedDespawnPenaltyPhase > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.stackcollidingviralslower.json", () -> SRPMixinsConfigHandler.tweaks.mobs.viralStackSpeedOnTouch > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.infsquidcap.json", () -> SRPMixinsConfigHandler.tweaks.spawning.mobCaps.waterParasiteCap > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.nexuscap.json", () -> SRPMixinsConfigHandler.tweaks.spawning.mobCaps.nexusCap > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.nodecolonyreset.json", () -> SRPMixinsConfigHandler.tweaks.parabiome.nodeColonyResetCheckFrequency > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.simbigspiderassimfix.json", () -> SRPMixinsConfigHandler.tweaks.coth.assimBigSpiderMinAssimilations > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.simmermancap.json", () -> SRPMixinsConfigHandler.tweaks.spawning.mobCaps.endSimmermenCap > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.spawninglight.json", () -> SRPMixinsConfigHandler.tweaks.spawning.blockLightThresholdTwo != 7);

		//Double disables
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.infsquidreach.json", () -> SRPMixinsConfigHandler.tweaks.mobs.waterParasites.infSquidAttackRange >= 0);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.fosternerf.json", () -> SRPMixinsConfigHandler.tweaks.potions.fosterChance >= 0);

		//Mod Compat
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.overlast.json", () -> Loader.isModLoaded("overlast"));
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.overlast_customphases.json", () -> OverLastCompat.shouldEnqueueOverLastMixins(OverLastCompat.OverLastVersion.FULL));
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.overlastlite_customphases.json", () -> OverLastCompat.shouldEnqueueOverLastMixins(OverLastCompat.OverLastVersion.LITE));
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.deepseadanger_customphases.json", () -> Loader.isModLoaded("srpdeepseadanger") && areCustomPhasesEnabled());
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srpextra_customphases.json", () -> Loader.isModLoaded("srpextra") && areCustomPhasesEnabled());

		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.bloodmoon.entirespawnfix.json", () -> Loader.isModLoaded("bloodmoon") && isFixSpawningEntirelyEnabled());

		//Incompat with my own shit - infestation spread overhaul
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.infestationpenalty.json", () -> !isInfestationOverhaulEnabled() && SRPMixinsConfigHandler.tweaks.phases.points.infestationPenaltyPhase > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.beckoninfestationlimit.json", () -> !isInfestationOverhaulEnabled() && SRPMixinsConfigHandler.fixes.infestation.fixInfestedBlockLimit);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.circularinfestationarea.json", () -> !isInfestationOverhaulEnabled() && SRPMixinsConfigHandler.tweaks.infestation.infestationAreaIsCircular);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.stopinfestedbeckondespawn.json", () -> !isInfestationOverhaulEnabled() && SRPMixinsConfigHandler.tweaks.infestation.stopRemainBeckonDespawn);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.customphasesnoinfestationoverhaul.json", () -> !isInfestationOverhaulEnabled() && areCustomPhasesEnabled());

		//Incompat with my own shit - biome spread overhaul
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.biomespreadpenalty.json", () -> !isBiomeSpreadOverhaulEnabled() && SRPMixinsConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase > -1);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.srp.biomespreadlimit.json", () -> !isBiomeSpreadOverhaulEnabled() && SRPMixinsConfigHandler.fixes.parabiome.fixBiomeSpreadingLimit);
		FermiumRegistryAPI.enqueueMixin(true, "mixins.srpmixins.customphasesnobiomespreadoverhaul.json", () -> !isBiomeSpreadOverhaulEnabled() && areCustomPhasesEnabled());
	}
	
	public static boolean isBiomeSpreadOverhaulEnabled(){
		return SRPMixinsConfigHandler.fixes.parabiome.biomeSpreadOverhaul;
	}

	public static boolean isInfestationOverhaulEnabled(){
		return SRPMixinsConfigHandler.tweaks.infestation.infestationOverhaul;
	}

	public static boolean isFixSpawningEntirelyEnabled(){
		return SRPMixinsConfigHandler.fixes.spawning.fixSpawningEntirely;
	}

	public static boolean areCustomPhasesEnabled() {
		boolean playerPhases = SRPMixinsConfigHandler.tweaks.phases.custom.usePlayerPhases;
		boolean chunkPhases = SRPMixinsConfigHandler.tweaks.phases.custom.useChunkPhases;
		return (playerPhases || chunkPhases);
	}

	@Override
	public String[] getASMTransformerClass()
	{
		return new String[0];
	}
	
	@Override
	public String getModContainerClass()
	{
		return null;
	}
	
	@Override
	public String getSetupClass()
	{
		return null;
	}
	
	@Override
	public void injectData(Map<String, Object> data) {
		// Runs after all coremods are constructed (BetterConfig transformer registered) but before FermiumBooter reads mixin toggles from the cfg file
		SRPMixinsConfigHandler.loadEarly();
	}
	
	@Override
	public String getAccessTransformerClass()
	{
		return null;
	}
}
