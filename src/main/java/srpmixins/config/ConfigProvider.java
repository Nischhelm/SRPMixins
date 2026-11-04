package srpmixins.config;

import srpmixins.Tags;
import srpmixins.config.providers.SRPMobConfigProvider;

import java.util.*;
import java.util.stream.Collectors;

public class ConfigProvider {
    public static List<Integer> whiteListedDeterrents;
    public static final Map<Integer, Integer> minFeralisations = new HashMap<>();
    public static final Map<String, Set<Integer>> blockBreakBlacklist = new HashMap<>();
    public static final Map<Integer, Integer> summonLimits = new HashMap<>();

    public static void init(){
        setupWhitelistedDeterrents();
        setupMinFeralisations();
        setupBlockBreakBlacklist();
        setupSummonLimits();
    }

    public static void reset(){
        whiteListedDeterrents.clear();
        minFeralisations.clear();
        blockBreakBlacklist.clear();
        summonLimits.clear();

        init();
    }

    private static void setupSummonLimits() {
        ConfigHandler.tweaks.spawning.summoningOverhaul.forEach((paraName, maxPoints) -> {
            int paraId = SRPMobConfigProvider.mobNameToParaIdMap.getOrDefault(paraName.trim(), Integer.MAX_VALUE);
            if (paraId == Integer.MAX_VALUE) Tags.LOGGER.warn("SRPMixins unable to parse summoning overhaul entry {}. Given para name not found in registry", paraName);
            else summonLimits.put(paraId, maxPoints);
        });
    }

    private static void setupBlockBreakBlacklist() {
        ConfigHandler.tweaks.items.blockBreakBlacklist.forEach((block, parasites) -> {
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

    private static void setupMinFeralisations() {
        ConfigHandler.tweaks.coth.minFeralisations.forEach((mobName, count) -> {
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
        whiteListedDeterrents = ConfigHandler.tweaks.infestation.whiteListedDeterrents.stream()
                .map(s -> SRPMobConfigProvider.mobNameToParaIdMap.get(s.replace("srparasites:","")))
                .collect(Collectors.toList());
    }

    public static int getLurePhaseMultiplier(byte phase){
        if(!ConfigHandler.tweaks.lures.variableCarcassValues) return 1;
        if(ConfigHandler.tweaks.lures.carcassPhaseMultis.length != SRPConfigProvider.getMaxPhase()+1) return 1;
        if(phase < 0 || phase > SRPConfigProvider.getMaxPhase()) return 1;
        return ConfigHandler.tweaks.lures.carcassPhaseMultis[phase];
    }
}
