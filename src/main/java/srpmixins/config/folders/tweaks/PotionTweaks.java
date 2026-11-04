package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class PotionTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.fosternerf.json", () -> SRPMixinsConfigHandler.tweaks.potions.fosterChance >= 0);
    }

    @Config.Comment({
            "Base SRP Foster effect (only given by Colony Carriers) is op.",
            "It makes adaptable parasites increase their resistances by one step about once every second (more exactly: 25 ticks)",
            "That might feel a bit much. You can set a chance here for this to succeed.",
            "Set to a negative value to disable the mixin."
    })
    @Config.Name("Foster Chance")
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = -0.01, max = 1)
    @Order(0)
    public float fosterChance = 0.02F;

    @Config.Comment({
            "Base SRP Fear has a modifiable damage multiplier for entities in the air (!onGround) or flying (capabilities.isFlying).",
            "Enable this toggle to make the damage multiplier only apply when actually flying, not when just jumping or falling."
    })
    @Config.Name("Fear Damage Only When Flying")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.feardmgcondition.json", defaultValue = false)
    @Order(1)
    public boolean fearDmgOnlyWhenFlying = false;
}
