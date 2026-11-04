package srpmixins.config.folders.modcompat;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class AntiqueAtlasCompatConfig {
    @Config.Comment("Renders custom tiles in the Antique Atlas for parasite biomes.")
    @Config.Name("Render Biome Tile")
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.antiqueatlas.renderbiometile.json", defaultValue = true)
    @MixinConfig.CompatHandling(
            modid = "antiqueatlas",
            desired = true,
            reason = "Mod Compat for Antique Atlas, requires Antique Atlas",
            warnIngame = false
    )
    @Config.RequiresMcRestart
    @Order(0)
    public boolean enableAntiqueAtlasCompat = true;
}
