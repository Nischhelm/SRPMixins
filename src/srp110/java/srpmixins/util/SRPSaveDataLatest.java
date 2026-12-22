package srpmixins.util;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.world.World;

/**
 * SRP 1.10+ SRPSaveData methods for code that compiles against SRP 1.9.21. Only usable if SRPVersion.isLegacy() is false.
 */
public abstract class SRPSaveDataLatest {
    public static SRPSaveData get(World world) {
        //The id only shows up in SRP's debug log when this call creates the save data
        return SRPSaveData.get(world, -1);
    }

    public static boolean setTotalKills(SRPSaveData data, int dimId, int points, boolean plus, World world, boolean canChangePhase, boolean isFromSleep, int srcId) {
        return data.setTotalKills(dimId, points, plus, world, canChangePhase, isFromSleep, srcId);
    }

    public static boolean setEvolutionPhase(SRPSaveData data, int dimId, byte phase, boolean override, World world) {
        return data.setEvolutionPhase(dimId, phase, override, world);
    }

    public static void setCooldown(SRPSaveData data, int seconds, World world, int dimId, boolean adding) {
        data.setCooldown(seconds, world, dimId, adding);
    }

    /** Only usable before SRP 1.10.10, which doesn't store dislodgements as codes */
    public static boolean isDislodgementCodeActive(World world, int position) {
        return get(world).getCurrentCode(world.provider.getDimension(), position) > 0;
    }

    public static boolean isLootXpCancelEnabled() {
        return SRPConfigSystems.disloLootXpCanc;
    }
}
