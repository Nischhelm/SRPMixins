package srpmixins.config;

import java.util.HashMap;
import java.util.Map;

/**
 * SRP Cotesia reads these maps by this class name for its parasite player scaling.
 * Maps are now unused, per dimension stats are done with Stat Increase Rules
 */
@Deprecated
public class SRPMixinsConfigProvider {
    public static final Map<Integer, Float> dimensionHealthMultipliers = new HashMap<>();
    public static final Map<Integer, Float> dimensionDmgMultipliers = new HashMap<>();
    public static final Map<Integer, Float> dimensionArmorMultipliers = new HashMap<>();
    public static final Map<Integer, Float> dimensionKBResMultipliers = new HashMap<>();
}
