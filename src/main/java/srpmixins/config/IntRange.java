package srpmixins.config;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

/**
 * A (min, max) pair shown as its own config category
 */
public class IntRange {
    @Config.Name("Min")
    @Config.RangeInt(min = 0)
    @Order(0)
    public int min;

    @Config.Name("Max")
    @Config.Comment("Values below Min count as Min")
    @Config.RangeInt(min = 0)
    @Order(1)
    public int max;

    /** BetterConfig needs this to copy the category */
    public IntRange() {}

    public IntRange(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public int getMax() {
        return Math.max(this.min, this.max);
    }
}
