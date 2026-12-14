package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;

public class PotionTweaks {
    public static final String NAME = "Potions";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment({
            "Base SRP Foster effect (only given by Colony Carriers) is op.",
            "It makes adaptable parasites increase their resistances by one step about once every second (more exactly: 25 ticks)",
            "That might feel a bit much. You can set a chance here for this to succeed.",
            "Set to a negative value to disable the mixin."
    })
    @Config.Name(FOSTER_CHANCE)
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = -0.01, max = 1)
    @Order(0)
    public float fosterChance = 0.02F;
    public static final String FOSTER_CHANCE = "Foster Chance";

    @Config.Comment({
            "Base SRP Fear has a modifiable damage multiplier for entities in the air (!onGround) or flying (capabilities.isFlying).",
            "Enable this toggle to make the damage multiplier only apply when actually flying, not when just jumping or falling."
    })
    @Config.Name(FEAR_DAMAGE_ONLY_WHEN_FLYING)
    @Config.RequiresMcRestart
    @Order(1)
    public boolean fearDmgOnlyWhenFlying = false;
    public static final String FEAR_DAMAGE_ONLY_WHEN_FLYING = "Fear Damage Only When Flying";
}
