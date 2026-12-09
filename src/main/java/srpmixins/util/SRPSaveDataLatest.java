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

    public static SRPSaveData get(World world) {
        try {
            if (get == null) get = MethodHandles.publicLookup().findStatic(SRPSaveData.class, "get", MethodType.methodType(SRPSaveData.class, World.class, int.class));
            //The id only shows up in SRP's debug log when this call creates the save data
            return (SRPSaveData) get.invokeExact(world, -1);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call SRPSaveData.get(World, int)", e);
        }
    }
}
