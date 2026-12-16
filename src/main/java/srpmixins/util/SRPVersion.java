package srpmixins.util;

import fermiumbooter.FermiumRegistryAPI;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.common.versioning.InvalidVersionSpecificationException;
import net.minecraftforge.fml.common.versioning.VersionRange;

/**
 * The installed SRP version. Without SRP installed counts as SRP 1.9.21. All methods are usable from mixin plugins, before mods are loaded.
 */
public abstract class SRPVersion {
    private static final String LEGACY = "1.9.21";
    private static Boolean legacy;

    /** True with SRP 1.9.21, which SRPMixins compiles against */
    public static boolean isLegacy() {
        if (legacy == null) legacy = isInRange("[" + LEGACY + "]");
        return legacy;
    }

    /** since inclusive, until exclusive, empty for no bound */
    public static boolean isBetween(String since, String until) {
        if (since.isEmpty() && until.isEmpty()) return true;
        return isInRange((since.isEmpty() ? "(" : "[" + since) + "," + until + ")");
    }

    /** Maven version range, e.g. "[1.10.0,1.10.10)" */
    public static boolean isInRange(String range) {
        if (FermiumRegistryAPI.isModPresent("srparasites")) return FermiumRegistryAPI.isModVersionInRange("srparasites", range);
        try {
            return VersionRange.createFromVersionSpec(range).containsVersion(new DefaultArtifactVersion(LEGACY));
        } catch (InvalidVersionSpecificationException e) {
            throw new IllegalArgumentException("SRPMixins: invalid SRP version range " + range, e);
        }
    }
}
