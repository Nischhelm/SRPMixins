package srpmixins.config;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import srpmixins.SRPMixins;
import srpmixins.Tags;
import srpmixins.config.providers.SRPMobConfigProvider;

import java.util.*;
import java.util.stream.Collectors;

public class SRPMixinsConfigProvider {
    // ---- SRP Cotesia reads these for parasite player scaling. They stay empty, per dimension stats are done with Stat Increase Rules ----
    public static final Map<Integer,Float> dimensionHealthMultipliers = new HashMap<>();
    public static final Map<Integer,Float> dimensionDmgMultipliers = new HashMap<>();
    public static final Map<Integer,Float> dimensionArmorMultipliers = new HashMap<>();
    public static final Map<Integer,Float> dimensionKBResMultipliers = new HashMap<>();
    // -----------------------------------------------------------------------------------------------------


    public static final Map<Integer, Set<String>> biomeSpawningBlacklists = new HashMap<>();
    public static float playerNeedlerMulti = 0.4F;
    public static List<Integer> whiteListedDeterrents;
    public static final Map<Integer, Integer> minFeralisations = new HashMap<>();
    public static final Map<String, Integer> foodBlacklist = new HashMap<>();
    public static final Map<String, Set<Integer>> blockBreakBlacklist = new HashMap<>();
    public static final Set<String> fireMultiDmgTypes = new HashSet<>();
    public static final Map<Integer, Integer> summonLimits = new HashMap<>();
    public static final Map<String, String> adaptationOverrides = new HashMap<>();

    public static void init(){
        setupBiomeBlacklistMap();
        setupPlayerNeedlerMulti();
        setupWhitelistedDeterrents();
        setupMinFeralisations();
        setupFoodBlacklist();
        setupBlockBreakBlacklist();
        setupFireMultiDmgTypes();
        setupSummonLimits();
        setupAdaptationOverrides();
    }

    public static void reset(){
        biomeSpawningBlacklists.clear();

        whiteListedDeterrents.clear();
        minFeralisations.clear();
        foodBlacklist.clear();
        blockBreakBlacklist.clear();
        fireMultiDmgTypes.clear();
        summonLimits.clear();
        adaptationOverrides.clear();

        init();
    }

    private static void setupAdaptationOverrides() {
        SRPMixinsConfigHandler.tweaks.adaptation.adaptationTypeOverrides.forEach((type, override) -> adaptationOverrides.put(type.trim(), override.trim()));
    }

    private static void setupSummonLimits() {
        SRPMixinsConfigHandler.tweaks.spawning.summoningOverhaul.forEach((paraName, maxPoints) -> {
            int paraId = SRPMobConfigProvider.mobNameToParaIdMap.getOrDefault(paraName.trim(), Integer.MAX_VALUE);
            if (paraId == Integer.MAX_VALUE) Tags.LOGGER.warn("SRPMixins unable to parse summoning overhaul entry {}. Given para name not found in registry", paraName);
            else summonLimits.put(paraId, maxPoints);
        });
    }

    private static void setupFireMultiDmgTypes() {
        fireMultiDmgTypes.addAll(SRPMixinsConfigHandler.tweaks.adaptation.fireMultiDmgTypes);
    }

    private static void setupBlockBreakBlacklist() {
        SRPMixinsConfigHandler.tweaks.items.blockBreakBlacklist.forEach((block, parasites) -> {
            Set<Integer> listedParaIds = new HashSet<>();
            for (String parasite : parasites) {
                String entry = parasite.trim();
                if (SRPMobConfigProvider.mobNameToParaIdMap.containsKey(entry)) listedParaIds.add(SRPMobConfigProvider.mobNameToParaIdMap.get(entry));
                else if (SRPMobConfigProvider.mobGroupToParaIdMap.containsKey(entry)) listedParaIds.addAll(SRPMobConfigProvider.mobGroupToParaIdMap.get(entry));
                else Tags.LOGGER.warn("SRPMixins unable to parse block break blacklist entry {} for block {}. Not a parasite mobname or group", entry, block);
            }
            blockBreakBlacklist.put(block.trim(), listedParaIds);
        });
    }

    private static void setupFoodBlacklist() {
        SRPMixinsConfigHandler.tweaks.items.foodBlacklist.forEach((item, meta) -> foodBlacklist.put(item.trim(), meta));
    }

    private static void setupMinFeralisations() {
        SRPMixinsConfigHandler.tweaks.coth.minFeralisations.forEach((mobName, count) -> {
            int paraId = SRPMobConfigProvider.mobNameToParaIdMap.getOrDefault(mobName.trim(), -1);
            if (paraId == -1) {
                try {
                    paraId = Integer.parseInt(mobName.trim()); //Compat for old config using para ids
                } catch (NumberFormatException ignored) {}
            }
            if (paraId == -1) Tags.LOGGER.warn("SRPMixins unable to parse Min Feralisation entry {}. Mob name doesn't exist", mobName);
            else if (!SRPMobConfigProvider.mobGroupToParaIdMap.get("FERAL").contains(paraId)) Tags.LOGGER.warn("SRPMixins unable to parse Min Feralisation entry {}. Not a feral parasite", mobName);
            else minFeralisations.put(paraId, count);
        });
    }

    private static void setupWhitelistedDeterrents() {
        whiteListedDeterrents = SRPMixinsConfigHandler.tweaks.infestation.whiteListedDeterrents.stream()
                .map(s -> SRPMobConfigProvider.mobNameToParaIdMap.get(s.replace("srparasites:","")))
                .collect(Collectors.toList());
    }

    private static void setupPlayerNeedlerMulti() {
        playerNeedlerMulti = SRPMixinsConfigHandler.fixes.potions.playerNeedlerMulti;
        if(playerNeedlerMulti < 0) playerNeedlerMulti = SRPConfigSystems.needlerDamage; //negative = use SRP default value
    }

    public static void setupBiomeBlacklistMap() {
        SRPMixinsConfigHandler.tweaks.spawning.biomeBlacklist.forEach((dim, biomes) -> {
            Set<String> blacklist = biomeSpawningBlacklists.computeIfAbsent(dim, k -> new HashSet<>());
            for (String biome : biomes) blacklist.add(biome.trim());
        });
    }

    public static int getLurePhaseMultiplier(byte phase){
        if(!SRPMixinsConfigHandler.tweaks.lures.variableCarcassValues) return 1;
        if(SRPMixinsConfigHandler.tweaks.lures.carcassPhaseMultis.length != SRPConfigProvider.getMaxPhase()+1) return 1;
        if(phase < 0 || phase > SRPConfigProvider.getMaxPhase()) return 1;
        return SRPMixinsConfigHandler.tweaks.lures.carcassPhaseMultis[phase];
    }
}
