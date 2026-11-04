package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class WeaponFixes {
    @Config.Comment("Fix parasites getting hit by sentient weapons not doing the correct things")
    @Config.Name("Fix parasite weapon damage")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.weapondamage.json", defaultValue = true)
    @Order(0)
    public boolean fixParasiteDmg = true;

    @Config.Comment("Make living weapons evolving to sentient keep their NBT")
    @Config.Name("Fix parasite weapon evolution NBT loss")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.sentnbtlossfix.json", defaultValue = true)
    @Order(1)
    public boolean fixSentientEvolutionNBT = true;

    @Config.Comment({
            "Sentient Maul uses as its first lore line the second lore line of the living scythe because of an id overlap.",
            "This makes Sentient Maul use a different lang key (ending in 69 instead of 10) for its first line to fix it."
    })
    @Config.Name("Fix Sentient Maul Lang Key")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.sentientmaullangkeyfix.json", defaultValue = true)
    @Order(2)
    public boolean fixSentMaulLangKey = true;
}
