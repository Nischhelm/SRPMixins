package srpmixins.config.providers;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.tweaks.MorePhasesConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntToDoubleFunction;
import java.util.function.ToDoubleFunction;

public class MorePhasesConfigProvider {
    private static final Map<Byte, List<Biome.SpawnListEntry>> spawnLists = new HashMap<>();

    public static List<Biome.SpawnListEntry> getSpawnList(int phase) {
        if(phase < Byte.MIN_VALUE || phase > Byte.MAX_VALUE) return null;
        return spawnLists.get((byte) phase);
    }

    @SuppressWarnings("unchecked")
    public static void initSpawnLists() {
        spawnLists.clear();
        for(MorePhasesConfig.PhaseSpawnEntry spawnEntry : ConfigHandler.tweaks.phases.morePhases.phaseSpawnList) {
            ResourceLocation mobId = new ResourceLocation(spawnEntry.mob.trim());
            Class<? extends Entity> mobClass = EntityList.getClass(mobId);
            if(mobClass == null || !EntityLiving.class.isAssignableFrom(mobClass)){
                Tags.LOGGER.warn("SRPMixins unable to parse \"More Phases\" Spawn List entry, mob doesn't exist or is not EntityLiving: {}", mobId.toString());
                continue;
            }

            Biome.SpawnListEntry entry = new Biome.SpawnListEntry((Class<? extends EntityLiving>) mobClass, spawnEntry.weight, spawnEntry.minGroup, spawnEntry.maxGroup);
            for (byte i : parsePhaseList(spawnEntry.phases))
                spawnLists.computeIfAbsent(i, k -> new ArrayList<>()).add(entry);
        }
    }


    //SRP 1.10+ per phase values. SRP has none above phase 10, so negative settings fall back to SRP's phase 10 value there
    public static double getLatestValue(int phase, ToDoubleFunction<MorePhasesConfig.PhaseSettings> setting, IntToDoubleFunction srpValue) {
        if(phase < 0) return srpValue.applyAsDouble(phase);
        double value = setting.applyAsDouble(ConfigHandler.tweaks.phases.morePhases.get(Math.min(phase, SRPConfigProvider.getMaxPhase())));
        return value >= 0 ? value : srpValue.applyAsDouble(Math.min(phase, 10));
    }

    public static String[] getLatestDislodgements(byte phase, Function<Byte, String[]> srpList) {
        if(phase < 0) return srpList.apply(phase);
        String[] list = ConfigHandler.tweaks.phases.morePhases.get(Math.min(phase, SRPConfigProvider.getMaxPhase())).dislodgements;
        if(list.length == 1 && MorePhasesConfig.SRP_DEFAULT.equalsIgnoreCase(list[0].trim())) return srpList.apply((byte) Math.min(phase, 10));
        return list;
    }

    //This is only called once if "More Phases" is enabled but the config isn't filled with current SRP values yet
    public static void initMorePhasesConfig() {
        int[] phaseKills = {0, SRPConfigSystems.phaseKillsOne, SRPConfigSystems.phaseKillsTwo, SRPConfigSystems.phaseKillsThree, SRPConfigSystems.phaseKillsFour, SRPConfigSystems.phaseKillsFive, SRPConfigSystems.phaseKillsSix, SRPConfigSystems.phaseKillsSeven, SRPConfigSystems.phaseKillsEight, SRPConfigSystems.phaseKillsNine, SRPConfigSystems.phaseKillsTen};
        double[] phaseKillCountPlus = {0.0F, SRPConfigSystems.phaseKillCountPlusOne, SRPConfigSystems.phaseKillCountPlusTwo, SRPConfigSystems.phaseKillCountPlusThree, SRPConfigSystems.phaseKillCountPlusFour, SRPConfigSystems.phaseKillCountPlusFive, SRPConfigSystems.phaseKillCountPlusSix, SRPConfigSystems.phaseKillCountPlusSeven, SRPConfigSystems.phaseKillCountPlusEight, SRPConfigSystems.phaseKillCountPlusNine, SRPConfigSystems.phaseKillCountPlusTen};
        String[] phaseWarning = {"", SRPConfigSystems.phaseWarningOne, SRPConfigSystems.phaseWarningTwo, SRPConfigSystems.phaseWarningThree, SRPConfigSystems.phaseWarningFour, SRPConfigSystems.phaseWarningFive, SRPConfigSystems.phaseWarningSix, SRPConfigSystems.phaseWarningSeven, SRPConfigSystems.phaseWarningEight, SRPConfigSystems.phaseWarningNine, SRPConfigSystems.phaseWarningTen};
        int[] cooldownSeconds = {0, SRPConfigSystems.phaseDelayTicksOne, SRPConfigSystems.phaseDelayTicksTwo, SRPConfigSystems.phaseDelayTicksThree, SRPConfigSystems.phaseDelayTicksFour, SRPConfigSystems.phaseDelayTicksFive, SRPConfigSystems.phaseDelayTicksSix, SRPConfigSystems.phaseDelayTicksSeven, SRPConfigSystems.phaseDelayTicksEight, SRPConfigSystems.phaseDelayTicksNine, SRPConfigSystems.phaseDelayTicksTen};
        int[] sleepPenalty = {SRPConfigSystems.sleepPenaltyZero, SRPConfigSystems.sleepPenaltyOne, SRPConfigSystems.sleepPenaltyTwo, SRPConfigSystems.sleepPenaltyThree, SRPConfigSystems.sleepPenaltyFour, SRPConfigSystems.sleepPenaltyFive, SRPConfigSystems.sleepPenaltySix, SRPConfigSystems.sleepPenaltySeven, SRPConfigSystems.sleepPenaltyEight, SRPConfigSystems.sleepPenaltyNine, SRPConfigSystems.sleepPenaltyTen};
        int[] phaseMinParasiteID = {SRPConfigSystems.phaseCancelParasiteIDZero, SRPConfigSystems.phaseCancelParasiteIDOne, SRPConfigSystems.phaseCancelParasiteIDTwo, SRPConfigSystems.phaseCancelParasiteIDThree, SRPConfigSystems.phaseCancelParasiteIDFour, SRPConfigSystems.phaseCancelParasiteIDFive, SRPConfigSystems.phaseCancelParasiteIDSix, SRPConfigSystems.phaseCancelParasiteIDSeven, SRPConfigSystems.phaseCancelParasiteIDEight, SRPConfigSystems.phaseCancelParasiteIDNine, SRPConfigSystems.phaseCancelParasiteIDTen};
        int[] phaseMaxParasiteID = {SRPConfigSystems.phaseMaxParasiteIDZero, SRPConfigSystems.phaseMaxParasiteIDOne, SRPConfigSystems.phaseMaxParasiteIDTwo, SRPConfigSystems.phaseMaxParasiteIDThree, SRPConfigSystems.phaseMaxParasiteIDFour, SRPConfigSystems.phaseMaxParasiteIDFive, SRPConfigSystems.phaseMaxParasiteIDSix, SRPConfigSystems.phaseMaxParasiteIDSeven, SRPConfigSystems.phaseMaxParasiteIDEight, SRPConfigSystems.phaseMaxParasiteIDNine, SRPConfigSystems.phaseMaxParasiteIDTen};
        List<List<String>> phaseSpawnListOriginal = Arrays.asList(Arrays.asList(SRPConfigSystems.phaseSpawnEntryZero), Arrays.asList(SRPConfigSystems.phaseSpawnEntryOne), Arrays.asList(SRPConfigSystems.phaseSpawnEntryTwo), Arrays.asList(SRPConfigSystems.phaseSpawnEntryThree), Arrays.asList(SRPConfigSystems.phaseSpawnEntryFour), Arrays.asList(SRPConfigSystems.phaseSpawnEntryFive), Arrays.asList(SRPConfigSystems.phaseSpawnEntrySix), Arrays.asList(SRPConfigSystems.phaseSpawnEntrySeven), Arrays.asList(SRPConfigSystems.phaseSpawnEntryEight), Arrays.asList(SRPConfigSystems.phaseSpawnEntryNine), Arrays.asList(SRPConfigSystems.phaseSpawnEntryTen));
        double[] reinforcementSystemChance = {0.0, SRPConfigSystems.reinforcementSystemChanceOne, SRPConfigSystems.reinforcementSystemChanceTwo, SRPConfigSystems.reinforcementSystemChanceThree, SRPConfigSystems.reinforcementSystemChanceFour, SRPConfigSystems.reinforcementSystemChanceFive, SRPConfigSystems.reinforcementSystemChanceSix, SRPConfigSystems.reinforcementSystemChanceSeven, SRPConfigSystems.reinforcementSystemChanceEight, SRPConfigSystems.reinforcementSystemChanceNine, SRPConfigSystems.reinforcementSystemChanceTen};
        int[] phaseResidue = {0, SRPConfigSystems.phaseResidueOne, SRPConfigSystems.phaseResidueTwo, SRPConfigSystems.phaseResidueThree, SRPConfigSystems.phaseResidueFour, SRPConfigSystems.phaseResidueFive, SRPConfigSystems.phaseResidueSix, SRPConfigSystems.phaseResidueSeven, SRPConfigSystems.phaseResidueEight, SRPConfigSystems.phaseResidueNine, SRPConfigSystems.phaseResidueTen};
        int[] phaseScentBonus = {SRPConfigSystems.phaseScentBonusZero,  SRPConfigSystems.phaseScentBonusOne,  SRPConfigSystems.phaseScentBonusTwo,  SRPConfigSystems.phaseScentBonusThree,  SRPConfigSystems.phaseScentBonusFour,  SRPConfigSystems.phaseScentBonusFive,  SRPConfigSystems.phaseScentBonusSix,  SRPConfigSystems.phaseScentBonusSeven,  SRPConfigSystems.phaseScentBonusEight,  SRPConfigSystems.phaseScentBonusNine,  SRPConfigSystems.phaseScentBonusTen};
        int[] phaseScentReaction = {SRPConfigSystems.phaseScentReactionZero,  SRPConfigSystems.phaseScentReactionOne,  SRPConfigSystems.phaseScentReactionTwo,  SRPConfigSystems.phaseScentReactionThree,  SRPConfigSystems.phaseScentReactionFour,  SRPConfigSystems.phaseScentReactionFive,  SRPConfigSystems.phaseScentReactionSix,  SRPConfigSystems.phaseScentReactionSeven,  SRPConfigSystems.phaseScentReactionEight,  SRPConfigSystems.phaseScentReactionNine,  SRPConfigSystems.phaseScentReactionTen};
        double[] mobSpawningCOTHChance = {0.0, SRPConfigSystems.mobSpawningCOTHChanceOne, SRPConfigSystems.mobSpawningCOTHChanceTwo, SRPConfigSystems.mobSpawningCOTHChanceThree, SRPConfigSystems.mobSpawningCOTHChanceFour, SRPConfigSystems.mobSpawningCOTHChanceFive, SRPConfigSystems.mobSpawningCOTHChanceSix, SRPConfigSystems.mobSpawningCOTHChanceSeven, SRPConfigSystems.mobSpawningCOTHChanceEight, SRPConfigSystems.mobSpawningCOTHChanceNine, SRPConfigSystems.mobSpawningCOTHChanceTen};
        double[] cropGrowStunned = {0.0, SRPConfigSystems.cropGrowStunnedOne, SRPConfigSystems.cropGrowStunnedTwo, SRPConfigSystems.cropGrowStunnedThree, SRPConfigSystems.cropGrowStunnedFour, SRPConfigSystems.cropGrowStunnedFive, SRPConfigSystems.cropGrowStunnedSix, SRPConfigSystems.cropGrowStunnedSeven, SRPConfigSystems.cropGrowStunnedEight, SRPConfigSystems.cropGrowStunnedNine, SRPConfigSystems.cropGrowStunnedTen};
        double[] nexusGrowStunChanceOne = {0, SRPConfigSystems.beckonStageIGrowPenaltyOne, SRPConfigSystems.beckonStageIGrowPenaltyTwo, SRPConfigSystems.beckonStageIGrowPenaltyThree, SRPConfigSystems.beckonStageIGrowPenaltyFour, SRPConfigSystems.beckonStageIGrowPenaltyFive, SRPConfigSystems.beckonStageIGrowPenaltySix, SRPConfigSystems.beckonStageIGrowPenaltySeven, SRPConfigSystems.beckonStageIGrowPenaltyEight, SRPConfigSystems.beckonStageIGrowPenaltyNine, SRPConfigSystems.beckonStageIGrowPenaltyTen};
        double[] nexusGrowStunChanceTwo = {0, SRPConfigSystems.beckonStageIIGrowPenaltyOne, SRPConfigSystems.beckonStageIIGrowPenaltyTwo, SRPConfigSystems.beckonStageIIGrowPenaltyThree, SRPConfigSystems.beckonStageIIGrowPenaltyFour, SRPConfigSystems.beckonStageIIGrowPenaltyFive, SRPConfigSystems.beckonStageIIGrowPenaltySix, SRPConfigSystems.beckonStageIIGrowPenaltySeven, SRPConfigSystems.beckonStageIIGrowPenaltyEight, SRPConfigSystems.beckonStageIIGrowPenaltyNine, SRPConfigSystems.beckonStageIIGrowPenaltyTen};
        double[] nexusGrowStunChanceThree = {0, SRPConfigSystems.beckonStageIIIGrowPenaltyOne, SRPConfigSystems.beckonStageIIIGrowPenaltyTwo, SRPConfigSystems.beckonStageIIIGrowPenaltyThree, SRPConfigSystems.beckonStageIIIGrowPenaltyFour, SRPConfigSystems.beckonStageIIIGrowPenaltyFive, SRPConfigSystems.beckonStageIIIGrowPenaltySix, SRPConfigSystems.beckonStageIIIGrowPenaltySeven, SRPConfigSystems.beckonStageIIIGrowPenaltyEight, SRPConfigSystems.beckonStageIIIGrowPenaltyNine, SRPConfigSystems.beckonStageIIIGrowPenaltyTen};

        List<MorePhasesConfig.PhaseSettings> phases = new ArrayList<>();
        for (int i = 0; i < phaseKills.length; i++) {
            MorePhasesConfig.PhaseSettings settings = new MorePhasesConfig.PhaseSettings();
            settings.points = phaseKills[i];
            settings.killCountPlus = phaseKillCountPlus[i];
            settings.warning = phaseWarning[i];
            settings.delay = cooldownSeconds[i];
            settings.sleepPenalty = sleepPenalty[i];
            settings.minParasiteId = phaseMinParasiteID[i];
            settings.maxParasiteId = phaseMaxParasiteID[i];
            settings.reinforcementChance = reinforcementSystemChance[i];
            settings.nexusGrowStunChanceOne = (float) nexusGrowStunChanceOne[i];
            settings.nexusGrowStunChanceTwo = (float) nexusGrowStunChanceTwo[i];
            settings.nexusGrowStunChanceThree = (float) nexusGrowStunChanceThree[i];
            settings.residueOdds = phaseResidue[i];
            settings.scentDeathBonus = phaseScentBonus[i];
            settings.scentReactionBonus = phaseScentReaction[i];
            settings.cothSpawnChance = mobSpawningCOTHChance[i];
            settings.cropGrowStunned = cropGrowStunned[i];
            phases.add(settings);
        }

        List<MorePhasesConfig.PhaseSpawnEntry> spawnList = new ArrayList<>();
        List<String> spawnEntriesAlreadyProcessed = new ArrayList<>();
        for (List<String> oldListToProcess : phaseSpawnListOriginal) {
            for (String spawnEntry : oldListToProcess) {
                if (spawnEntriesAlreadyProcessed.contains(spawnEntry)) continue;
                spawnEntriesAlreadyProcessed.add(spawnEntry);
                //Pattern: modid:mobname;minGroupCount;maxGroupCount;weight
                String[] split = spawnEntry.split(";");
                try {
                    spawnList.add(new MorePhasesConfig.PhaseSpawnEntry(
                            getPhaseListsContainingEntryAsString(spawnEntry, phaseSpawnListOriginal),
                            split[0].trim(),
                            Integer.parseInt(split[1].trim()),
                            Integer.parseInt(split[2].trim()),
                            Integer.parseInt(split[3].trim())
                    ));
                } catch (Exception e) {
                    Tags.LOGGER.warn("SRPMixins unable to copy SRP phase spawn entry {} to \"More Phases\", expected pattern modid:mobName;minGroupCount;maxGroupCount;spawnWeight", spawnEntry);
                }
            }
        }

        ConfigHandler.tweaks.phases.morePhases.phases = phases;
        ConfigHandler.tweaks.phases.morePhases.phaseSpawnList = spawnList;
        BetterConfigManager.sync(Tags.MODID);
    }

    public static String getPhaseListsContainingEntryAsString(String spawnEntry, List<List<String>> phaseSpawnListOriginal) {
        List<Integer> phases = new ArrayList<>();
        String phasesToSpawnIn = "";
        for(int i = 0; i <= phaseSpawnListOriginal.size(); i++) {
            //we go one index further to always clear the list at the end
            if(i < phaseSpawnListOriginal.size() && phaseSpawnListOriginal.get(i).contains(spawnEntry)) {
                phases.add(i);
            }
            //Should trigger on the first spawn list that doesn't contain the current entry
            else if(!phases.isEmpty()){
                //startPhase - endPhase
                if(phases.size() >= 2) phasesToSpawnIn += phases.get(0) + " - " + phases.get(phases.size()-1) + ", ";
                    //single phases
                else phasesToSpawnIn += phases.get(0) + ", ";
                phases.clear();
            }
        }
        return phasesToSpawnIn.substring(0, phasesToSpawnIn.length()-2); //remove last ", "
    }

    public static List<Byte> parsePhaseList(String phasePart) {
        //Pattern: 0 - 2, 4, 10, ...
        String phasesToSpawnIn = phasePart.trim();
        String[] split = phasesToSpawnIn.split(",");
        List<Byte> spawnPhases = new ArrayList<>();

        try {
            for (String s : split) {
                //Pattern: min - max
                if (s.contains("-")) {
                    String[] split2 = s.split("-");
                    if (split2.length < 2) {
                        Tags.LOGGER.warn("SRPMixins unable to parse Phase part of a Spawn List entry, expected minPhase - maxPhase, provided was: {}", s);
                        continue;
                    }
                    byte minPhase = Byte.parseByte(split2[0].trim());
                    byte maxPhase = Byte.parseByte(split2[1].trim());
                    for (byte i = minPhase; i <= maxPhase; i++)
                        spawnPhases.add(i);
                    //Pattern: specificPhase
                } else
                    spawnPhases.add(Byte.parseByte(s.trim()));
            }
        } catch (Exception e) {
            Tags.LOGGER.warn("SRPMixins unable to parse Phase part of a Spawn List entry, expected pattern 0 - 2, 4, 10, .... Provided was: {}", phasePart);
            e.printStackTrace(System.out);
        }

        return spawnPhases;
    }
}
