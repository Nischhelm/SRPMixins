package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class DamageFixes {
    public static final String NAME = "Damage";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("The melee auras of Ancient Dreadnaughts, Bogles and Wraiths and the homing missiles of Ancient Overlords and Haunters use fixed damage values that ignore damage multipliers. This fixes it, using the base damages below.")
    @Config.Name(FIX_MELEE_AURA_AND_HOMING_MISSILE_DAMAGE)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean fixMeleeAuraAndMissileDamage = true;
    public static final String FIX_MELEE_AURA_AND_HOMING_MISSILE_DAMAGE = "Fix Melee Aura and Homing Missile Damage";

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
    @SRPVersions(until = "1.10.10")
    @Order(3)
    public float dreadnaughtMeleeDamage = 32;

    @Config.Comment("Bogle melee aura base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Bogle melee aura base damage")
    @Config.RangeInt(min = 0)
    @SRPVersions(until = "1.10.10")
    @Order(4)
    public float bogleMeleeDamage = 25;

    @Config.Comment("Wraith melee aura base damage. Will be increased by various multipliers (SRP global damage multiplier and Stat Increase Rules)")
    @Config.Name("Wraith melee aura base damage")
    @Config.RangeInt(min = 0)
    @SRPVersions(until = "1.10.10")
    @Order(5)
    public float wraithMeleeDamage = 25;

    @Config.Comment({
            "Most parasite projectiles (bombs, spineballs, the balls of Elvia, Lencia, Anged, Alafha, Webball and DragonE) deal fixed damage values that ignore the shooters attack damage.",
            "This makes them use the attack damage attribute of the shooter, so the SRP damage multipliers and Stat Increase Rules apply to them.",
            "Webballs don't deal damage with SRP 1.10+."
    })
    @Config.Name(PROJECTILES_USE_ATTACK_ATTRIBUTE)
    @Config.RequiresMcRestart
    @Order(6)
    public boolean projectilesUseAttackAttribute = true;
    public static final String PROJECTILES_USE_ATTACK_ATTRIBUTE = "Projectiles Use Attack Attribute";

    @Config.Comment("Prevent spineballs (green projectiles shot by various parasites) from damaging armor if the hit failed, for example due to iframes.")
    @Config.Name(FIX_SPINEBALL_ARMOR_DAMAGE)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(7)
    public boolean fixSpineballArmorDamage = true;
    public static final String FIX_SPINEBALL_ARMOR_DAMAGE = "Fix Spineball Armor Damage";
}
