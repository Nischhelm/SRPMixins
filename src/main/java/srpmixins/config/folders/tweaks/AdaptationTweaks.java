package srpmixins.config.folders.tweaks;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.SRPMixins;
import srpmixins.Tags;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

@MixinConfig(name = Tags.MODID)
public class AdaptationTweaks {
    @Config.Comment({
            "Overhaul Living/Sentient Armor adaptation, making it more performant and fixing some issues.",
            "Fixes that are included without a toggle:",
            "- When combining living+sentient gear, will use the point multiplier of each armor piece instead of using the last checked one."
    })
    @Config.Name("Overhaul Adaptation")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(earlyMixin = "mixins.srpmixins.vanilla.adaptationoverhaul.json", lateMixin = "mixins.srpmixins.srp.adaptationoverhaul.json", defaultValue = true)
    @Order(0)
    public boolean overhaulAdaptation = true;

    @Config.Comment({
            "Wearing Living or Sentient Armor is supposed to apply the SRP config \"Mob Fire Damage Multiplier\" to any fire (inFire/onFire) dmg the player takes, as well as any dmg when the player is burning (isBurning). In those cases, adapting to the dmg is also supposed to fail. Fire dmg doing that didn't work in base SRP due to a bug.",
            "Use this list to modify how it works when \"Overhaul Adaptation\" is enabled.",
            "Originally intended would be inFire, onFire, isBurning, actual SRP behavior is just isBurning.",
            "Possible additions would be lava, hotFloor and fireworks, or just fully disabling the feature by clearing the list."
    })
    @Config.Name("Fire Multiplier Dmg Types")
    @Order(1)
    public List<String> fireMultiDmgTypes = new ArrayList<>(Arrays.asList(
            "isBurning"
    ));

    @Config.Comment({
            "How effective Living or Sentient Armor adaptations are while the player is burning (or taking fire damage types listed in \"Fire Multiplier Dmg Types\").",
            "0.0 = SRP behavior, adaptations don't work at all (damage is only increased by 4x).",
            "1.0 = Adaptations work at full effectiveness no matter the burning.",
            "0.5 = Adaptations are half as effective when burning (e.g. 80% reduction becomes 40%)."
    })
    @Config.Name("Burning Adaptation Effectiveness")
    @Config.RangeDouble(min = 0.0, max = 1.0)
    @Order(2)
    public double burningAdaptationEffectiveness = 0.5;

    @Config.Comment({
            "Damage multiplier when wearing Living/Sentient Armor and taking fire damage or being on fire.",
            "Set to 1.0 to disable extra fire damage. SRP default is 4.0.",
            "This is only used if \"Fire Multiplier Dmg Types\" is not empty."
    })
    @Config.Name("Fire Damage Multiplier Override")
    @Config.RangeDouble(min = 1.0, max = 10.0)
    @Order(3)
    public double fireDamageMultiplier = 2.0;

    @Config.Comment("SRPMixins adds a recipe to reset adaptation on Living/Sentient Armor. This needs you to surround the armor with four of the named item (format modid:item or modid:item:meta or modid:item for metadata 0). To disable the recipe, clear this config and restart the game.\n" +
            "For CraftTweaker users there is also a method to use for custom recipes, using srpmixins.StackHelper.removeAdaptation(IItemStack stack);")
    @Config.Name("Adaptation Reset Item")
    @Order(4)
    public String adaptationResetItem = "contenttweaker:blood_tear";

    @Config.Comment("Optional item in the corner spots of the crafting table for the adaptation reset recipe (same format as primary reset item). Keep empty for air/empty")
    @Config.Name("Adaptation Second Reset Item")
    @Order(5)
    public String adaptationResetItemTwo = "";

    @Config.Comment({
            "Overrides what damage types should be counted as what other damage types. Use NONE to not adapt to it.",
            "Pattern: damagetype=overridingdamagetype"
    })
    @Config.Name("Adaptation Type Overrides")
    @Order(6)
    public LinkedHashMap<String, String> adaptationTypeOverrides = new LinkedHashMap<String, String>() {{
        put("srparasites:homming", "thrown");
    }};
}
