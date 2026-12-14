package srpmixins.util.customphasemechanics;

import com.dhanantry.scapeandrunparasites.client.celestial.CelestialObjectDefinition;
import com.dhanantry.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import com.dhanantry.scapeandrunparasites.network.SRPNetwork;
import com.dhanantry.scapeandrunparasites.world.celestial.CelestialNightData;
import com.dhanantry.scapeandrunparasites.world.celestial.PacketCelestialNightState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * SRP 1.10+ celestial nights with custom phases: SRP rolls the events of a night for the whole dimension regardless of phase,
 * each player only sees them and parasites only get their effects where the phase allows them. Forced events and dark days stay dimension wide.
 */
public class CelestialPhases {
    public static final String TWENTY_SEVEN = "twenty_seven";
    private static final String DARK_DAYS = "dark_days";

    private static final Map<UUID, Integer> SENT_PHASES = new HashMap<>();

    public static int getPhase(World world, @Nullable EntityPlayer player, @Nullable BlockPos pos) {
        return SRPSaveDataInterface.get(world, player, pos, EnumSRPSaveDataMethod.GET_PHASE).getEvolutionPhase(world.provider.getDimension());
    }

    private static boolean isPhaseAllowed(String id, int phase) {
        if (DARK_DAYS.equals(id)) return true;
        CelestialObjectDefinition def = CelestialObjectRegistry.getById(id);
        return def == null || def.isPhaseAllowed(phase);
    }

    //The given active event ids that are forced or allowed in that phase
    public static Set<String> filter(World world, Set<String> ids, int phase) {
        Set<String> forced = CelestialNightData.get(world).getOrCreate(world.provider.getDimension()).forced;
        Set<String> out = new HashSet<>();
        for (String id : ids) if (forced.contains(id) || isPhaseAllowed(id, phase)) out.add(id);
        return out;
    }

    public static Set<String> filter(World world, Set<String> ids, @Nullable EntityPlayer player, @Nullable BlockPos pos) {
        return filter(world, ids, getPhase(world, player, pos));
    }

    //The given active event ids that are active for at least one player in the world
    public static Set<String> filterForAnyPlayer(World world, Set<String> ids) {
        Set<String> out = new HashSet<>();
        for (EntityPlayer player : world.playerEntities) out.addAll(filter(world, ids, player, null));
        return out;
    }

    public static void sync(EntityPlayerMP player) {
        World world = player.world;
        int dim = world.provider.getDimension();
        int phase = getPhase(world, player, null);
        CelestialNightData.DimState state = CelestialNightData.get(world).getOrCreate(dim);
        SENT_PHASES.put(player.getUniqueID(), phase);
        SRPNetwork.CHANNEL.sendTo(new PacketCelestialNightState(dim, phase, state.nightIndex, filter(world, state.active, phase), state.forced), player);
    }

    public static void syncIfPhaseChanged(EntityPlayerMP player) {
        Integer sent = SENT_PHASES.get(player.getUniqueID());
        if (sent == null || sent != getPhase(player.world, player, null)) sync(player);
    }

    public static void forget(EntityPlayer player) {
        SENT_PHASES.remove(player.getUniqueID());
    }
}
