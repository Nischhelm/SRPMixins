package srpmixins.util;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.world.World;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Access to SRP 1.10+ SRPSaveData methods that SRPMixins can't compile against, since it compiles against SRP 1.9.21.
 * Only usable if {@link SRPVersion#isLegacy()} is false.
 */
public abstract class SRPSaveDataLatest {
    private static MethodHandle get;
    private static MethodHandle setTotalKills;
    private static MethodHandle setEvolutionPhase;
    private static MethodHandle setCooldown;

    public static SRPSaveData get(World world) {
        try {
            if (get == null) get = MethodHandles.publicLookup().findStatic(SRPSaveData.class, "get", MethodType.methodType(SRPSaveData.class, World.class, int.class));
            //The id only shows up in SRP's debug log when this call creates the save data
            return (SRPSaveData) get.invokeExact(world, -1);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call SRPSaveData.get(World, int)", e);
        }
    }

    public static boolean setTotalKills(SRPSaveData data, int dimId, int points, boolean plus, World world, boolean canChangePhase, boolean isFromSleep, int srcId) {
        try {
            if (setTotalKills == null) setTotalKills = MethodHandles.publicLookup().findVirtual(SRPSaveData.class, "setTotalKills", MethodType.methodType(boolean.class, int.class, int.class, boolean.class, World.class, boolean.class, boolean.class, int.class));
            return (boolean) setTotalKills.invokeExact(data, dimId, points, plus, world, canChangePhase, isFromSleep, srcId);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call SRPSaveData.setTotalKills", e);
        }
    }

    public static boolean setEvolutionPhase(SRPSaveData data, int dimId, byte phase, boolean override, World world) {
        try {
            if (setEvolutionPhase == null) setEvolutionPhase = MethodHandles.publicLookup().findVirtual(SRPSaveData.class, "setEvolutionPhase", MethodType.methodType(boolean.class, int.class, byte.class, boolean.class, World.class));
            return (boolean) setEvolutionPhase.invokeExact(data, dimId, phase, override, world);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call SRPSaveData.setEvolutionPhase", e);
        }
    }

    public static void setCooldown(SRPSaveData data, int seconds, World world, int dimId, boolean adding) {
        try {
            if (setCooldown == null) setCooldown = MethodHandles.publicLookup().findVirtual(SRPSaveData.class, "setCooldown", MethodType.methodType(void.class, int.class, World.class, int.class, boolean.class));
            setCooldown.invokeExact(data, seconds, world, dimId, adding);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call SRPSaveData.setCooldown", e);
        }
    }
}
