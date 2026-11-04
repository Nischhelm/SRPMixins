package srpmixins.compat.overlast;

import fermiumbooter.FermiumRegistryAPI;
import srpmixins.config.SRPMixinsConfigHandler;

public class OverLastCompat {
    public enum OverLastVersion {
        FULL,
        LITE,
        NONE
    }

    public static OverLastVersion getOverLastVersion(){
        if(!FermiumRegistryAPI.isModPresent("overlast")) return OverLastVersion.NONE;

        if(FermiumRegistryAPI.isModVersionInRange("overlast", "[0.0,0.1)")) //lite: 0.0.x
            return OverLastVersion.LITE;
        else
            return OverLastVersion.FULL;
    }

    public static boolean shouldEnqueueOverLastMixins(OverLastVersion versionCompare) {
        OverLastVersion version = getOverLastVersion();
        if(version != versionCompare) return false;

        boolean customPhases = SRPMixinsConfigHandler.tweaks.phases.custom.isEnabled();
        boolean overlastEnabled = SRPMixinsConfigHandler.modcompat.enableOverLastCustomPhases;

        return customPhases && overlastEnabled;
    }
}
