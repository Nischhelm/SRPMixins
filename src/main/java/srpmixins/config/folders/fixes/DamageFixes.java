package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID)
public class DamageFixes {
    @Config.Comment("The melee auras of Ancient Dreadnaughts, Bogles and Wraiths and the homing missiles of Ancient Overlords and Haunters use fixed damage values that ignore damage multipliers. This fixes it, using the base damages below.")
    @Config.Name("Fix Melee Aura and Homing Missile Damage")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.damagefix.json", defaultValue = true)
    @Order(0)
    public boolean fixMeleeAuraAndMissileDamage = true;

    @Config.Comment("Ancient Overlord homing missile base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Overlord projectile base damage")
    @Config.RangeInt(min = 0)
    @Order(1)
    public float overlordProjectileDamage = 50;

    @Config.Comment("Haunter homing missile base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Haunter projectile base damage")
    @Config.RangeInt(min = 0)
    @Order(2)
    public float haunterProjectileDamage = 32;

    @Config.Comment("Ancient Dreadnaught melee aura base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Dreadnaught melee aura base damage")
    @Config.RangeInt(min = 0)
    @Order(3)
    public float dreadnaughtMeleeDamage = 32;

    @Config.Comment("Bogle melee aura base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Bogle melee aura base damage")
    @Config.RangeInt(min = 0)
    @Order(4)
    public float bogleMeleeDamage = 25;

    @Config.Comment("Wraith melee aura base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Wraith melee aura base damage")
    @Config.RangeInt(min = 0)
    @Order(5)
    public float wraithMeleeDamage = 25;

    @Config.Comment({
            "Most parasite projectiles (bombs, spineballs, the balls of Elvia, Lencia, Anged, Alafha, Webball and DragonE) deal fixed damage values that ignore the shooters attack damage.",
            "This makes them use the attack damage attribute of the shooter, so the SRP damage multipliers and Stat Increase Rules apply to them."
    })
    @Config.Name("Projectiles Use Attack Attribute")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.projectileattackattribute.json", defaultValue = true)
    @Order(6)
    public boolean projectilesUseAttackAttribute = true;

    @Config.Comment("Prevent spineballs (green projectiles shot by various parasites) from damaging armor if the hit failed, for example due to iframes.")
    @Config.Name("Fix Spineball Armor Damage")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.spineballarmorfix.json", defaultValue = true)
    @Order(7)
    public boolean fixSpineballArmorDamage = true;
}
