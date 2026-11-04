package srpmixins.config.folders.tweaks;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class LureTweaks {
    @Config.Comment("Make Carcass point reduction amount be based on current phase, see multipliers below")
    @Config.Name("Carcass Phase Dependent")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.variablecarcasses.json", defaultValue = false)
    @Order(0)
    public boolean variableCarcassValues = false;

    @Config.Comment("Phase multiplier on carcass values (0 to 10). Default values are balanced against Carcasses having values of 1,3,10,40,100,1000 for the 6 available Carcass variants in SRPSystems cfg.")
    @Config.Name("Carcass Phase Multipliers")
    @Order(1)
    public int[] carcassPhaseMultis = {
            40,
            40,
            80,
            1000,
            6000,
            50000,
            200000,
            200000,
            200000,
            400000,
            400000
    };

    @Config.Comment("Make using Lures add their cooldown to current cooldown instead of setting it to a fixed value, possibly even reducing the cooldown by doing that")
    @Config.Name("Lures stack cooldown")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.lurecooldownstack.json", defaultValue = true)
    @Order(2)
    public boolean lureCooldownStacking = true;

    @Config.Comment("If enabled, disallows using lures and carcasses until the current phase at least matches their inherent phase")
    @Config.Name("Block Lures until respective phase")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.blockluresuntilphase.json", defaultValue = false)
    @Order(3)
    public boolean blockLureUntilRespPhase = false;

    @Config.Comment("If enabled, carcasses can maximally decrease the phase by 1. At max they can reduce from some phase at 99% to the phase one lower at 0%, so max the span of two entire phases. Need to use multiple carcasses to decrease by more than one phase.")
    @Config.Name("Carcasses decrease max one phase")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.luresmaxdecreaseonephase.json", defaultValue = false)
    @Order(4)
    public boolean decreaseMaxOnePhase = false;
}
