package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

import java.util.LinkedHashMap;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class WeaponTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.weaponatkspeed.json");
    }

    @Config.Comment("Fully disable the sentient evolution mechanic where living weapons/armor/bow evolve to sentient after x kills")
    @Config.Name("Disable Sentient Evolution Mechanic")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.sentevodisable.json", defaultValue = false)
    @Order(0)
    public boolean disableSentientEvolution = false;

    @Config.Comment("Sentient weapons keep counting parasite kills(/HP) even though it doesn't do anything for them. Set to true to remove this Tooltip")
    @Config.Name("Remove Parasite Kills tooltip from sentient weapons")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.senttooltipremove.json", defaultValue = true)
    @Order(1)
    public boolean removeSentientSRPKillsTooltip = true;

    @Config.Comment("Copy the same sentient evolution handling of living weapons to living armor and living bow")
    @Config.Name("Sentient Armor+Bow Evolution")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.armorbowevo.json", defaultValue = true)
    @Order(2)
    public boolean addArmorBowEvolution = true;

    @Config.Comment({
            "When living gear evolves to sentient, by default that gear is dropped on the ground. Set to true to keep in inventory.",
            "(If for whatever reason the stack has more than one item, it will always drop the evolved gear)",
            "Note: for armor and bow this only applies if \"Sentient Armor+Bow Evolution\" is enabled"
    })
    @Config.Name("Keep Evolved Gear")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.keepevolvedgear.json", defaultValue = false)
    @Order(3)
    public boolean keepEvolvedGear = false;

    @Config.Comment("Will allow living and sentient gear to be repaired by the items they are created with. Vile Shell for Armor, Infectious Blade Fragment for Weapons, Dried Tendons for Bows.")
    @Config.Name("Repairable Gear")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.repairableweapons.json", defaultValue = true)
    @Order(4)
    public boolean repairableGear = true;

    @Config.Comment("Change how living armor evolves to sentient. \n" +
            "DEAL_DAMAGE: gets points when players kill mobs, depending how much health they have, same as living weapons. \n" +
            "TAKE_DAMAGE: gets points when players take damage.")
    @Config.Name("Armor Evolution System")
    @Order(5)
    public EnumArmorEvolution armorEvoType = EnumArmorEvolution.DEAL_DAMAGE;
    public enum EnumArmorEvolution {DEAL_DAMAGE, TAKE_DAMAGE}

    @Config.Comment("If enabled, living gear will only get points when interacting (killing/taking dmg from) parasites, not just any mob.")
    @Config.Name("Evolution Only From Parasites")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.weaponevoonlyonparas.json", defaultValue = false)
    @Order(6)
    public boolean onlyParasites = false;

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
