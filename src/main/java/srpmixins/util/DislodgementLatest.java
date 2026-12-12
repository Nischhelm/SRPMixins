package srpmixins.util;

import net.minecraft.world.World;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Access to SRP 1.10+ dislodgements, which don't exist in SRP 1.9.21 that SRPMixins compiles against.
 * Only usable if {@link SRPVersion#isLegacy()} is false.
 */
public abstract class DislodgementLatest {
    private static final int LOOT_XP_CANCEL = 18;
    private static final boolean HAS_CODES = SRPVersion.isBetween("1.10.0", "1.10.11");
    private static MethodHandle isLootXpCancelActive;

    /** True while the dislodgement is active that stops parasites from dropping loot and xp */
    public static boolean isLootXpCancelActive(World world) {
        if (HAS_CODES) return !world.isRemote && SRPSaveDataLatest.isLootXpCancelEnabled() && SRPSaveDataLatest.isDislodgementCodeActive(world, LOOT_XP_CANCEL);
        try {
            if (isLootXpCancelActive == null) {
                Class<?> disloState = Class.forName("com.dhanantry.scapeandrunparasites.world.dislodgement.DisloState");
                Class<?> disloType = Class.forName("com.dhanantry.scapeandrunparasites.world.dislodgement.DislodgementType");
                MethodHandle isActive = MethodHandles.publicLookup().findStatic(disloState, "isActive", MethodType.methodType(boolean.class, World.class, disloType));
                isLootXpCancelActive = MethodHandles.insertArguments(isActive, 1, disloType.getField("LOOT_XP_CANCEL").get(null));
            }
            return (boolean) isLootXpCancelActive.invokeExact(world);
        } catch (Throwable e) {
            throw new RuntimeException("SRPMixins: could not call DisloState.isActive(World, DislodgementType)", e);
        }
    }
}
