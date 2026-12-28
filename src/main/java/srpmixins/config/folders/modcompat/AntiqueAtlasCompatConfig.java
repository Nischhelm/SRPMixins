package srpmixins.config.folders.modcompat;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.ModCompatConfig;
import srpmixins.util.SRPVersions;

public class AntiqueAtlasCompatConfig {
    public static final String NAME = "Antique Atlas";
    public static final String DIR = ModCompatConfig.DIR + "." + NAME;

    @Config.Comment("Renders custom tiles in the Antique Atlas for parasite biomes.")
    @Config.Name(RENDER_BIOME_TILE)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean enableAntiqueAtlasCompat = true;
    public static final String RENDER_BIOME_TILE = "Render Biome Tile";
}
