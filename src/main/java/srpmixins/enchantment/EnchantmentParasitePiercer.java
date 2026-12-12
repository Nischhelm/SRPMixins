package srpmixins.enchantment;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;

import javax.annotation.Nonnull;

public class EnchantmentParasitePiercer extends Enchantment {

    public EnchantmentParasitePiercer(String name, Rarity rarity, EnumEnchantmentType type, EntityEquipmentSlot... slots) {
        super(rarity, type, slots);
        this.name = name;
        this.setRegistryName(Tags.MODID, name);
    }

    @Override
    public int getMaxLevel() {
        return ConfigHandler.tweaks.enchantments.piercer.maxLvl;
    }

    @Override
    public int getMinEnchantability(int enchantmentLevel) {
        return 20 + 10 * (enchantmentLevel-1);
    }

    @Override
    public int getMaxEnchantability(int enchantmentLevel) {
        return this.getMinEnchantability(enchantmentLevel) + 50;
    }

    //SRP weapons already ignore the damage cap
    @Override
    public boolean canApplyAtEnchantingTable(@Nonnull ItemStack stack) {
        return !(stack.getItem() instanceof WeaponToolMeleeBase) && super.canApplyAtEnchantingTable(stack);
    }

    @Override
    public boolean isTreasureEnchantment()
    {
        return ConfigHandler.tweaks.enchantments.piercer.isTreasure;
    }

    @Override
    @Nonnull
    public String getTranslatedName(int level) {
        return this.getPrefix() + super.getTranslatedName(level);
    }

    @Override
    public boolean canApplyTogether(@Nonnull Enchantment ench) {
        return (!ConfigHandler.tweaks.enchantments.piercer.incompatible || !ench.equals(Enchantments.FIRE_ASPECT)) && super.canApplyTogether(ench);
    }

    public String getPrefix() {
        return TextFormatting.DARK_PURPLE+"";
    }
}