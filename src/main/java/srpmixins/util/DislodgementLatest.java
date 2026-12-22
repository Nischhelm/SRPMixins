package srpmixins.util;

import net.minecraft.world.World;

/** SRP 1.10+ dislodgements, which don't exist in SRP 1.9.21 that SRPMixins compiles against */
public abstract class DislodgementLatest {
    private static final int LOOT_XP_CANCEL = 18;
    private static final boolean HAS_CODES = SRPVersion.isBetween("1.10.0", "1.10.10");

    /** True while the dislodgement is active that stops parasites from dropping loot and xp */
    public static boolean isLootXpCancelActive(World world) {
        return HAS_CODES && !world.isRemote && SRPSaveDataLatest.isLootXpCancelEnabled() && SRPSaveDataLatest.isDislodgementCodeActive(world, LOOT_XP_CANCEL);
    }
}
