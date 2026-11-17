package srpmixins.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import srpmixins.mixin.cothtweaks.EntityLivingDropChancesAccessor;

public class PickedUpItemDrops {
    //vanilla sets this drop chance for items a mob picked up
    private static final float PICKUP_DROP_CHANCE = 2.0F;

    /** Drops and removes all items the mob picked up. Mobs that are already dying drop them in onDeath instead. */
    public static void dropPickedUpItems(Entity entity) {
        if (!(entity instanceof EntityLiving) || entity.world.isRemote) return;
        EntityLiving living = (EntityLiving) entity;
        if (living.getHealth() <= 0) return;

        EntityLivingDropChancesAccessor accessor = (EntityLivingDropChancesAccessor) living;
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            float[] dropChances = slot.getSlotType() == EntityEquipmentSlot.Type.HAND ? accessor.srpmixins$getHandsDropChances() : accessor.srpmixins$getArmorDropChances();
            if (dropChances[slot.getIndex()] != PICKUP_DROP_CHANCE) continue;

            ItemStack stack = living.getItemStackFromSlot(slot);
            if (stack.isEmpty()) continue;

            living.entityDropItem(stack, 0.0F);
            living.setItemStackToSlot(slot, ItemStack.EMPTY);
        }
    }
}
