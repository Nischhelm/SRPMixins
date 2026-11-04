package srpmixins.rules;

import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;
import srpmixins.config.folders.tweaks.SpawningTweaks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConversionPathways {

    private static final Map<String, Map<String, Integer>> conversionPathwayLocks = new HashMap<>();

    public static int getConversionPhaseLock(String mobIn, String mobOut) {
        if (!conversionPathwayLocks.containsKey(mobIn) || !conversionPathwayLocks.get(mobIn).containsKey(mobOut)){
            if(SRPMixinsConfigHandler.tweaks.spawning.autoFillConversionRules) setConversionPathwayLock(mobIn, mobOut, -2);
            return -2;
        }
        return conversionPathwayLocks.get(mobIn).get(mobOut);
    }

    private static void setConversionPathwayLock(String mobIn, String mobOut, int defaultValue) {
        conversionPathwayLocks.computeIfAbsent(mobIn, mob -> new HashMap<>()).put(mobOut, defaultValue);
    }

    public static void reset(){
        conversionPathwayLocks.clear();
        init();
    }

    public static void init(){
        for(SpawningTweaks.ConversionRule rule : SRPMixinsConfigHandler.tweaks.spawning.conversionRules)
            setConversionPathwayLock(rule.mobIn.trim().replace("srparasites:",""), rule.mobOut.trim().replace("srparasites:",""), rule.minPhase);
    }

    @SubscribeEvent
    public static void writeConversionLockConfig(PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.player.world.isRemote) return;

        int mapEntries = 0;
        for(Map<String, Integer> v : conversionPathwayLocks.values())
            mapEntries += v.size();

        if(mapEntries > SRPMixinsConfigHandler.tweaks.spawning.conversionRules.size()){
            List<SpawningTweaks.ConversionRule> configList = new ArrayList<>();
            for(Map.Entry<String, Map<String, Integer>> bigEntry : conversionPathwayLocks.entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(Collectors.toList())) {
                for (Map.Entry<String, Integer> smallEntry : bigEntry.getValue().entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(Collectors.toList())) {
                    configList.add(new SpawningTweaks.ConversionRule(bigEntry.getKey(), smallEntry.getKey(), smallEntry.getValue()));
                }
            }
            SRPMixinsConfigHandler.tweaks.spawning.conversionRules = configList;
            BetterConfigManager.sync(Tags.MODID);
        }
    }
}
