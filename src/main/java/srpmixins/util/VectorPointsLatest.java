package srpmixins.util;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Daily evolution points from vectors (EIVs), which only exist in SRP 1.10+ and not in SRP 1.9.21 that SRPMixins compiles against.
 * Only usable if {@link SRPVersion#isLegacy()} is false.
 */
public abstract class VectorPointsLatest {
    private static MethodHandle pointCap;
    private static double pointsPerHealth = -1;
    private static double pointsPerHealthOutbreak = -1;

    /** Same as what SRP gives a dimension in this phase for the given total vector health */
    public static int getDailyPoints(int vectorHealth, byte phase) {
        try {
            if (pointCap == null) {
                Class<?> configWorld = Class.forName("com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld");
                Class<?> commandEvolution = Class.forName("com.dhanantry.scapeandrunparasites.network.SRPCommandEvolution");
                pointsPerHealth = configWorld.getField("originDailyEPPoints").getDouble(null);
                pointsPerHealthOutbreak = configWorld.getField("originDailyEPPointsOutBreak").getDouble(null);
                pointCap = MethodHandles.publicLookup().findStatic(commandEvolution, "getVectorPointCap", MethodType.methodType(int.class, int.class));
            }
            long points = (long) (vectorHealth * (phase == -1 ? pointsPerHealthOutbreak : pointsPerHealth));
            return (int) Math.min(points, (int) pointCap.invokeExact((int) phase));
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not calculate the daily vector points", e);
        }
    }
}
