package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.LinkedHashMap;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.util.SRPVersions;

public class WeaponTweaks {
    public static final String NAME = "Weapons and Armor";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment("Fully disable the sentient evolution mechanic where living weapons/armor/bow evolve to sentient after x kills")
    @Config.Name(DISABLE_SENTIENT_EVOLUTION_MECHANIC)
    @Config.RequiresMcRestart
    @Order(0)
    public boolean disableSentientEvolution = false;
    public static final String DISABLE_SENTIENT_EVOLUTION_MECHANIC = "Disable Sentient Evolution Mechanic";

    @Config.Comment("Sentient weapons keep counting parasite kills(/HP) even though it doesn't do anything for them. Set to true to remove this Tooltip")
    @Config.Name(REMOVE_PARASITE_KILLS_TOOLTIP_FROM_SENTIENT_WEAPONS)
    @Config.RequiresMcRestart
    @Order(1)
    public boolean removeSentientSRPKillsTooltip = true;
    public static final String REMOVE_PARASITE_KILLS_TOOLTIP_FROM_SENTIENT_WEAPONS = "Remove Parasite Kills tooltip from sentient weapons";

    @Config.Comment("Copy the same sentient evolution handling of living weapons to living armor and living bow.\n" +
            "With SRP 1.10+ this only applies to the bow, as SRP evolves living armor itself.")
    @Config.Name(SENTIENT_ARMOR_BOW_EVOLUTION)
    @Config.RequiresMcRestart
    @Order(2)
    public boolean addArmorBowEvolution = true;
    public static final String SENTIENT_ARMOR_BOW_EVOLUTION = "Sentient Armor+Bow Evolution";

    @Config.Comment({
            "When living gear evolves to sentient, by default that gear is dropped on the ground. Set to true to keep in inventory.",
            "(If for whatever reason the stack has more than one item, it will always drop the evolved gear)",
            "Note: for armor and bow this only applies if \"Sentient Armor+Bow Evolution\" is enabled"
    })
    @Config.Name(KEEP_EVOLVED_GEAR)
    @Config.RequiresMcRestart
    @Order(3)
    public boolean keepEvolvedGear = false;
    public static final String KEEP_EVOLVED_GEAR = "Keep Evolved Gear";

    @Config.Comment("Will allow living and sentient gear to be repaired by the items they are created with. Vile Shell for Armor, Infectious Blade Fragment for Weapons, Dried Tendons for Bows.")
    @Config.Name(REPAIRABLE_GEAR)
    @Config.RequiresMcRestart
    @Order(4)
    public boolean repairableGear = true;
    public static final String REPAIRABLE_GEAR = "Repairable Gear";

    @Config.Comment("Change how living armor evolves to sentient. \n" +
            "DEAL_DAMAGE: gets points when players kill mobs, depending how much health they have, same as living weapons. \n" +
            "TAKE_DAMAGE: gets points when players take damage.\n" +
            "Not used with SRP 1.10+, which evolves living armor itself.")
    @Config.Name("Armor Evolution System")
    @SRPVersions(until = "1.10.0")
    @Order(5)
    public EnumArmorEvolution armorEvoType = EnumArmorEvolution.DEAL_DAMAGE;
    public enum EnumArmorEvolution {DEAL_DAMAGE, TAKE_DAMAGE}

    @Config.Comment("If enabled, living gear will only get points when interacting (killing/taking dmg from) parasites, not just any mob.")
    @Config.Name(EVOLUTION_ONLY_FROM_PARASITES)
    @Config.RequiresMcRestart
    @Order(6)
    public boolean onlyParasites = false;
    public static final String EVOLUTION_ONLY_FROM_PARASITES = "Evolution Only From Parasites";

    @Config.Comment("You can modify the default attack speed of all living+sentient weapons here. This mixin is always active, as i didnt find a good way to disable it.")
    @Config.Name("Weapon Attack Speeds")
    @Config.RequiresMcRestart
    @Order(7)
    public LinkedHashMap<String, Double> attackSpeeds = new LinkedHashMap<String, Double>() {{
        put("Living Scythe", 0.9);
        put("Living Axe", 0.9);
        put("Living Sword", 0.9);
        put("Living Cleaver", 0.9);
        put("Living Maul", 0.9);
        put("Living Lance", 0.9);
        put("Sentient Scythe", 0.7);
        put("Sentient Axe", 0.7);
        put("Sentient Sword", 0.7);
        put("Sentient Cleaver", 0.7);
        put("Sentient Maul", 0.7);
        put("Sentient Lance", 0.7);
    }};
}
