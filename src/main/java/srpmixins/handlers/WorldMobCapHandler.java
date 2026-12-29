package srpmixins.handlers;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import srpmixins.compat.CompatUtil;
import srpmixins.compat.SRPExtraCompat;
import srpmixins.config.ConfigHandler;
import srpmixins.event.WorldMobCapEvent;
import srpmixins.rules.ruleset.MobCapRuleSet;
import srpmixins.util.ParasiteCreatureType;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.HashMap;
import java.util.Map;

public class WorldMobCapHandler {

    @SubscribeEvent
    public static void onSetMobCap(WorldMobCapEvent event) {
        int dimId = event.getWorld().provider.getDimension();

        if (event.getType() != ParasiteCreatureType.PARASITE) {
            //For player phases and chunk phases the normal SRP checkspawn event handler blocks the spawns, this is just for performance
            if (!CustomPhaseModes.playerPhases() && !CustomPhaseModes.chunkPhases())
                if (SRPSaveData.get(event.getWorld()).getEvolutionPhase(dimId) >= SRPConfigSystems.evolutionNoParasiteSpawnDenied)
                    event.setMobCap(0);
            return;
        }

        if(MobCapRuleSet.INSTANCE.hasNoRules()) return; //no rules set

        Map<String, Object> actualValues = new HashMap<>();
        actualValues.put("dim", dimId);
        actualValues.put("nodes", SRPWorldData.get(event.getWorld()).getNodes("x").size());

        double multi = 0;
        if (CustomPhaseModes.playerPhases()) {
            //Avg over all players
            int counter = 0;
            for (EntityPlayer player : event.getWorld().playerEntities) {
                if (player.isSpectator()) continue;
                actualValues.put("phase", SRPSaveDataInterface.get(event.getWorld(), player, null, EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(dimId));
                multi += MobCapRuleSet.INSTANCE.getTotalMulti(actualValues);
                counter++;
            }
            if (counter != 0) multi /= counter;
            else multi = 1;
        }
        else if (CustomPhaseModes.chunkPhases()) {
            //Avg over all loaded chunks
            int counter = 0;
            for (ChunkPos pos : event.getEligibleChunks()) {
                actualValues.put("phase", SRPSaveDataInterface.get(event.getWorld(), null, pos.getBlock(8, 0, 8), EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(dimId));
                multi += MobCapRuleSet.INSTANCE.getTotalMulti(actualValues);
                counter++;
            }
            if (counter != 0) multi /= counter;
            else multi = 1;
        }
        else {
            actualValues.put("phase", SRPSaveData.get(event.getWorld()).getEvolutionPhase(dimId));
            multi = MobCapRuleSet.INSTANCE.getTotalMulti(actualValues);
        }

        //Set mob cap
        if (multi != 1) event.setMobCap((int) (event.getMobCap() * multi));
    }

    public static final Map<Integer, Integer> nexusCount = new HashMap<>();
    public static final Map<Integer, Integer> waterCount = new HashMap<>();
    public static final Map<Integer, Integer> gnatCount = new HashMap<>();
    public static final Map<Integer, Integer> scentCount = new HashMap<>(); //SRP doesn't add a playercount dependency so we don't either
    public static int end_simmermanCount = 0;

    @SubscribeEvent
    public static void onWorldServerTick(TickEvent.WorldTickEvent event){
        if(event.world.isRemote) return;
        if(event.phase != TickEvent.Phase.START) return;

        int dimId = event.world.provider.getDimension();

        int nexus = 0, water = 0, gnats = 0, scents = 0, simmermen = 0;
        for (Entity entity : event.world.loadedEntityList) {
            if (entity instanceof EntityParasiticScent) scents++;
            if (!(entity instanceof EntityParasiteBase)) continue;
            if (((EntityParasiteBase) entity).isNoDespawnRequired()) continue; //same as World.countEntities

            if (entity instanceof EntityPStationaryArchitect) nexus++;
            else if (entity instanceof EntityInfSquid || entity instanceof EntityLum || (CompatUtil.srpextra.isLoaded() && SRPExtraCompat.isWaterParasite(entity))) water++;
            else if (entity instanceof EntityAta) gnats++;
            else if (entity instanceof EntityInfEnderman || entity instanceof EntityInfEndermanHead || entity instanceof EntityFerEnderman) simmermen++;
        }

        nexusCount.put(dimId, nexus);
        waterCount.put(dimId, water);
        gnatCount.put(dimId, gnats);
        scentCount.put(dimId, scents);
        if (dimId == 1) end_simmermanCount = simmermen;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoinWorld(EntityJoinWorldEvent event){
        //Keeping the cached mobCaps up to date during a tick
        World world = event.getWorld();
        if(world.isRemote) return;
        if(event.isCanceled()) return;
        if(!(event.getEntity() instanceof EntityParasiteBase)) return;
        EntityParasiteBase parasite = (EntityParasiteBase) event.getEntity();
        if(parasite.isNoDespawnRequired()) return; //same as World.countEntities
        int dimId = event.getWorld().provider.getDimension();

        if (ConfigHandler.tweaks.spawning.mobCaps.nexusCap >= 0 && parasite instanceof EntityPStationaryArchitect)
            nexusCount.merge(dimId, 1, Integer::sum);
        else if (ConfigHandler.tweaks.spawning.mobCaps.waterParasiteCap >= 0 && (parasite instanceof EntityInfSquid || parasite instanceof EntityLum || (CompatUtil.srpextra.isLoaded() && SRPExtraCompat.isWaterParasite(parasite))))
            waterCount.merge(dimId, 1, Integer::sum);
        else if(parasite instanceof EntityAta)
            gnatCount.merge(dimId, 1, Integer::sum);
        else if(dimId == 1 && (parasite instanceof EntityInfEnderman || parasite instanceof EntityInfEndermanHead || parasite instanceof EntityFerEnderman))
            end_simmermanCount++;
    }
}
