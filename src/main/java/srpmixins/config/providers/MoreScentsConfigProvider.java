package srpmixins.config.providers;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraft.util.WeightedRandom;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.config.folders.tweaks.MoreScentsConfig;

import java.util.*;

import static srpmixins.config.providers.MorePhasesConfigProvider.getPhaseListsContainingEntryAsString;

public final class MoreScentsConfigProvider {

    //This is only called once if "More Scents" is enabled but the config isn't filled with current SRP values yet
    public static void initMoreScentsConfig() {
        int[] pointsRequired = {0, SRPConfigSystems.scentLevelPointsOne, SRPConfigSystems.scentLevelPointsTwo, SRPConfigSystems.scentLevelPointsThree, SRPConfigSystems.scentLevelPointsFour, SRPConfigSystems.scentLevelPointsFive, SRPConfigSystems.scentLevelPointsSix, SRPConfigSystems.scentLevelPointsSeven, SRPConfigSystems.scentLevelPointsEight};
        int[] waveMin = {SRPConfigSystems.scentWaveMinimumZero, SRPConfigSystems.scentWaveMinimumOne, SRPConfigSystems.scentWaveMinimumTwo, SRPConfigSystems.scentWaveMinimumThree, SRPConfigSystems.scentWaveMinimumFour, SRPConfigSystems.scentWaveMinimumFive, SRPConfigSystems.scentWaveMinimumSix, SRPConfigSystems.scentWaveMinimumSeven, SRPConfigSystems.scentWaveMinimumEight};
        int[] waveMax = {SRPConfigSystems.scentWaveMaximumZero, SRPConfigSystems.scentWaveMaximumOne, SRPConfigSystems.scentWaveMaximumTwo, SRPConfigSystems.scentWaveMaximumThree, SRPConfigSystems.scentWaveMaximumFour, SRPConfigSystems.scentWaveMaximumFive, SRPConfigSystems.scentWaveMaximumSix, SRPConfigSystems.scentWaveMaximumSeven, SRPConfigSystems.scentWaveMaximumEight};
        int[] mobMin  = {SRPConfigSystems.scentWaveMinMobWaveZero, SRPConfigSystems.scentWaveMinMobWaveOne, SRPConfigSystems.scentWaveMinMobWaveTwo, SRPConfigSystems.scentWaveMinMobWaveThree, SRPConfigSystems.scentWaveMinMobWaveFour, SRPConfigSystems.scentWaveMinMobWaveFive, SRPConfigSystems.scentWaveMinMobWaveSix, SRPConfigSystems.scentWaveMinMobWaveSeven, SRPConfigSystems.scentWaveMinMobWaveEight};
        int[] mobMax  = {SRPConfigSystems.scentWaveMaxMobWaveZero, SRPConfigSystems.scentWaveMaxMobWaveOne, SRPConfigSystems.scentWaveMaxMobWaveTwo, SRPConfigSystems.scentWaveMaxMobWaveThree, SRPConfigSystems.scentWaveMaxMobWaveFour, SRPConfigSystems.scentWaveMaxMobWaveFive, SRPConfigSystems.scentWaveMaxMobWaveSix, SRPConfigSystems.scentWaveMaxMobWaveSeven, SRPConfigSystems.scentWaveMaxMobWaveEight};

        List<List<String>> scentSpawnListOriginal = Arrays.asList(Arrays.asList(SRPConfigSystems.scentLevelZero), Arrays.asList(SRPConfigSystems.scentLevelOne), Arrays.asList(SRPConfigSystems.scentLevelTwo), Arrays.asList(SRPConfigSystems.scentLevelThree), Arrays.asList(SRPConfigSystems.scentLevelFour), Arrays.asList(SRPConfigSystems.scentLevelFive), Arrays.asList(SRPConfigSystems.scentLevelSix), Arrays.asList(SRPConfigSystems.scentLevelSeven), Arrays.asList(SRPConfigSystems.scentLevelEight));
        List<MoreScentsConfig.WaveSpawnEntry> waveSpawnList = new ArrayList<>();
        List<String> spawnEntriesAlreadyProcessed = new ArrayList<>();

        for(List<String> oldListToProcess : scentSpawnListOriginal){
            for(String spawnEntry : oldListToProcess) {
                if(spawnEntriesAlreadyProcessed.contains(spawnEntry)) continue;
                spawnEntriesAlreadyProcessed.add(spawnEntry);
                waveSpawnList.add(new MoreScentsConfig.WaveSpawnEntry(getPhaseListsContainingEntryAsString(spawnEntry, scentSpawnListOriginal), spawnEntry.replace("srparasites:", ""), 1));
            }
        }

        Map<String, Integer> deathValues = new LinkedHashMap<String, Integer>(){{
            put("ASSIMILATED", SRPConfig.infectedOneMindDeathV);
            put("FERAL", SRPConfig.feralOneMindDeathV);
            put("HIJACKED", SRPConfig.feralOneMindDeathV);
            put("PRIMITIVE", SRPConfig.primitiveOneMindDeathV);
            put("ADAPTED", SRPConfig.adaptedOneMindDeathV);
            put("PURE", SRPConfig.pureOneMindDeathV);
            put("PREEMINENT", SRPConfig.preeminentOneMindDeathV);
            put("ANCIENT", SRPConfig.ancientOneMindDeathV);
            put("host", SRPConfig.primitiveOneMindDeathV);
            put("hostii", SRPConfig.adaptedOneMindDeathV);
            put("thrall", SRPConfig.primitiveOneMindDeathV);
            put("mangler", SRPConfig.pureOneMindDeathV);
        }};

        LinkedHashMap<String, Integer> sortedDeathValues = new LinkedHashMap<>();
        deathValues.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).forEach(e -> sortedDeathValues.put(e.getKey(), e.getValue()));

        List<MoreScentsConfig.ScentLevelSettings> levels = new ArrayList<>();
        for(int i = 0; i < pointsRequired.length; i++)
            levels.add(new MoreScentsConfig.ScentLevelSettings(pointsRequired[i], waveMin[i], waveMax[i], mobMin[i], mobMax[i]));

        SRPMixinsConfigHandler.tweaks.scents.levels = levels;
        SRPMixinsConfigHandler.tweaks.scents.waveSpawnList = waveSpawnList;
        SRPMixinsConfigHandler.tweaks.scents.deathValues = sortedDeathValues;
        BetterConfigManager.sync(Tags.MODID);
    }

    public static void init(){
        initDeathValues();
        initSpawnLists();
    }

    private static final Map<Integer, List<SpawnEntryItem>> spawnLists = new HashMap<>();
    private static void initSpawnLists(){
        for(MoreScentsConfig.WaveSpawnEntry spawnEntry : SRPMixinsConfigHandler.tweaks.scents.waveSpawnList) {
            String mobid = spawnEntry.mob.trim();
            if(!mobid.contains(":")) mobid = "srparasites:" + mobid;

            SpawnEntryItem entry = new SpawnEntryItem(mobid, spawnEntry.weight);
            for (int i : MorePhasesConfigProvider.parsePhaseList(spawnEntry.levels)) {
                spawnLists.computeIfAbsent(i, k -> new ArrayList<>());
                spawnLists.get(i).add(entry);
            }
        }
    }

    public static final Map<String, Integer> deathValues = new HashMap<>();
    public static void initDeathValues(){
        SRPMixinsConfigHandler.tweaks.scents.deathValues.forEach((mobOrGroup, value) -> {
            String mobOrGroupId = mobOrGroup.trim();
            if(!SRPMobConfigProvider.mobGroupToParaIdMap.containsKey(mobOrGroupId) && !mobOrGroupId.contains(":"))
                mobOrGroupId = "srparasites:" + mobOrGroupId;
            deathValues.put(mobOrGroupId, value);
        });
    }

    public static void reset(){
        spawnLists.clear();
        deathValues.clear();
        init();
    }

    public static String getRandomWaveSpawnListEntry(Random rand, int scentPhase) {
        return WeightedRandom.getRandomItem(rand, spawnLists.getOrDefault(scentPhase, Collections.emptyList())).entry;
    }

    public static class SpawnEntryItem extends WeightedRandom.Item {
        public final String entry;
        public SpawnEntryItem(String entry, int weight) {
            super(weight);
            this.entry = entry;
        }
    }
}
