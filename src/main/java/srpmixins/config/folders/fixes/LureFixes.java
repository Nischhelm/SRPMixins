package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class LureFixes {
    @Config.Comment("Make Carcasses reduce points while cooldown is active")
    @Config.Name("Fix Carcasses not working during cooldown")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.cooldownbypass.json", defaultValue = true)
    @Order(0)
    public boolean fixCarcassDuringCooldown = true;

    @Config.Comment("When using faint lures, SRP also calls setCooldown for lures 9 and 10 (they forgot to set a break). This fixes it.")
    @Config.Name("Fix Cooldown Overflow")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.lureoverflowfix.json", defaultValue = true)
    @Order(1)
    public boolean fixCooldownOverflow = true;

    @Config.Comment("Carcasses spawn scents with a certain level dependent on their own level. These scents will fall back to lvl 0 once they get updated once. This fixes it.")
    @Config.Name("Fix Carcass Scent Level")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.carcassscentlvlfix.json", defaultValue = true)
    @Order(2)
    public boolean fixCarcassScentLvl = true;

    @Config.Comment("Only allow carcasses built from 5 lures of the same type. Without this fix, only the level of the center lure matters")
    @Config.Name("Force carcass all same lure type")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.carcasssamelures.json", defaultValue = true)
    @Order(3)
    public boolean forceCarcassSameLureVariant = true;
}
