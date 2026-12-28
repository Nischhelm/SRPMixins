package srpmixins.rules;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.config.providers.SRPMobConfigProvider;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConversionPathways {

    public static String getNameForEntity(Entity entity){
        if(entity instanceof EntityParasiteBase){
            int paraId = ((EntityParasiteBase) entity).getParasiteIDRegister();
            return SRPMobConfigProvider.paraIdToMobName.getOrDefault(paraId,"");
        } else {
            ResourceLocation locIn = EntityList.getKey(entity);
            if(locIn != null) return locIn.toString();
            else return "";
        }
    }

    public static boolean isPhaseLocked(Entity entityIn, String mobOut){
        if(entityIn.world.isRemote || !SRPConfigSystems.useEvolution) return false;

        String mobIn = getNameForEntity(entityIn);
        return !mobIn.isEmpty() && isPhaseLocked(entityIn, mobIn, mobOut);
    }

    public static boolean isPhaseLocked(Entity entityIn, String mobIn, String mobOut){
        int currPhase = SRPSaveDataInterface.get(entityIn.world, null, entityIn.getPosition(), EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(entityIn.world.provider.getDimension());
        int phaseLock = getConversionPhaseLock(mobIn, mobOut);
        return currPhase < phaseLock;
    }

    private static final Map<String, Map<String, Integer>> conversionPathwayLocks = new HashMap<>();

    public static int getConversionPhaseLock(String mobIn, String mobOut) {
        if (!conversionPathwayLocks.containsKey(mobIn) || !conversionPathwayLocks.get(mobIn).containsKey(mobOut)){
            if(ConfigHandler.tweaks.spawning.autoFillConversionRules) setConversionPathwayLock(mobIn, mobOut, -2);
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
        for(SpawningTweaks.ConversionRule rule : ConfigHandler.tweaks.spawning.conversionRules)
            setConversionPathwayLock(rule.mobIn.trim().replace("srparasites:",""), rule.mobOut.trim().replace("srparasites:",""), rule.minPhase);
    }

    @SubscribeEvent
    public static void writeConversionLockConfig(PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.player.world.isRemote) return;

        int mapEntries = 0;
        for(Map<String, Integer> v : conversionPathwayLocks.values())
            mapEntries += v.size();

        if(mapEntries > ConfigHandler.tweaks.spawning.conversionRules.size()){
            List<SpawningTweaks.ConversionRule> configList = new ArrayList<>();
            for(Map.Entry<String, Map<String, Integer>> bigEntry : conversionPathwayLocks.entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(Collectors.toList())) {
                for (Map.Entry<String, Integer> smallEntry : bigEntry.getValue().entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(Collectors.toList())) {
                    configList.add(new SpawningTweaks.ConversionRule(bigEntry.getKey(), smallEntry.getKey(), smallEntry.getValue()));
                }
            }
            ConfigHandler.tweaks.spawning.conversionRules = configList;
            BetterConfigManager.sync(Tags.MODID);
        }
    }
}
