package srpmixins.util;

import fermiumbooter.FermiumRegistryAPI;

/**
 * SRPMixins is made for SRP 1.9.21. With newer SRP versions only mixins annotated with {@link SupportsLatestSRP} get applied
 * and SRPMixins' own features stay off.
 */
public abstract class SRPVersion {
    private static Boolean legacy;

    /** Usable from mixin plugins, before mods are loaded */
    public static boolean isLegacy() {
        if (legacy == null) legacy = !FermiumRegistryAPI.isModPresent("srparasites") || FermiumRegistryAPI.isModVersionInRange("srparasites", "[1.9.21]");
        return legacy;
    }
}
