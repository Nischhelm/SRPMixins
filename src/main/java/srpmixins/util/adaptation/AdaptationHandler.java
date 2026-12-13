package srpmixins.util.adaptation;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.util.SRPVersion;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class AdaptationHandler {
    private static final String LEGACY_CAPABILITY_KEY = Tags.MODID + ":adaptation";

    /**
     * Adaptations are stored in SRP's NBT lists and parsed on first access, the parsed result is cached on the ItemStack
     * until those lists get replaced, such as by a sync from the server
     * @return the adaptations of the given ItemStack, or null if it can't adapt
     */
    @Nullable
    public static Adaptation get(ItemStack stack) {
        if(stack.isEmpty() || !(stack.getItem() instanceof WeaponToolArmorBase) || stack.getMaxStackSize() != 1) return null;

        NBTTagCompound tag = stack.getTagCompound();
        NBTBase names = tag == null ? null : tag.getTag(Adaptation.NAMES_KEY);
        NBTBase counts = tag == null ? null : tag.getTag(Adaptation.COUNTS_KEY);

        IAdaptationHolder holder = (IAdaptationHolder) (Object) stack;
        Adaptation cached = holder.srpmixins$getAdaptation();
        if(cached != null && cached.isReadFrom(names, counts)) return cached;

        Adaptation adaptation = new Adaptation(stack, names, counts);
        holder.srpmixins$setAdaptation(adaptation);
        return adaptation;
    }

    /**
     * Moves adaptations saved as a Forge capability by older versions of SRPMixins back into SRP's NBT lists
     * @param stackNBT the full saved ItemStack NBT, including ForgeCaps
     */
    public static void migrateLegacyCapability(ItemStack stack, NBTTagCompound stackNBT) {
        if(!(stack.getItem() instanceof WeaponToolArmorBase)) return;
        if(!stackNBT.hasKey("ForgeCaps", 10)) return;
        NBTTagCompound caps = stackNBT.getCompoundTag("ForgeCaps");
        if(!caps.hasKey(LEGACY_CAPABILITY_KEY, 10)) return;
        NBTTagList list = caps.getCompoundTag(LEGACY_CAPABILITY_KEY).getTagList("list", 10);
        if(list.isEmpty()) return;

        NBTTagCompound tag = stack.getTagCompound();
        if(tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        if(tag.hasKey(Adaptation.NAMES_KEY)) return;

        Map<String, Integer> adaptations = new LinkedHashMap<>();
        for(int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            adaptations.put(entry.getString("type"), entry.getInteger("count"));
        }
        Adaptation.writeLists(tag, adaptations);
    }

    private static void countHits(EntityPlayer player, float amount) {
        for (ItemStack stack : player.inventory.armorInventory) {
            if (!(stack.getItem() instanceof WeaponToolArmorBase)) continue;
            NBTTagCompound tag = stack.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }
            tag.setInteger("srphits", (int) (tag.getInteger("srphits") + amount));
        }
    }

    @SubscribeEvent
    public static void onPlayerHurt(LivingHurtEvent event) {
        if (event.getSource() == null) return;
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;

        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if(player.inventory.armorInventory.stream().noneMatch(stack -> stack.getItem() instanceof WeaponToolArmorBase))
            return;

        float amount = event.getAmount();
        DamageSource source = event.getSource();
        Entity immediateSource = source.getImmediateSource();

        boolean isFireDamage = ConfigHandler.tweaks.adaptation.fireMultiDmgTypes.contains(source.damageType) ||
                ConfigHandler.tweaks.adaptation.fireMultiDmgTypes.contains("isBurning") && player.isBurning();

        //SRP 1.10+ evolves Living armor after it took enough damage, counted in its armor handling that gets cancelled
        if (!isFireDamage && !SRPVersion.isLegacy()) countHits(player, amount);

        if (isFireDamage) {
            amount *= (float) ConfigHandler.tweaks.adaptation.fireDamageMultiplier;

            // default SRP behavior
            if (ConfigHandler.tweaks.adaptation.burningAdaptationEffectiveness <= 0.0) {
                event.setAmount(amount);
                return;
            }
        }

        float reductionAmount = 0.0F;

        String damageTypeName = "";
        byte blackListType = 0;
        if (immediateSource != null || ConfigHandler.fixes.adaptation.fixNullAdaptation) {
            if (immediateSource instanceof EntityPlayer) damageTypeName = immediateSource.getName();
            else if (immediateSource instanceof EntityLivingBase) {
                ResourceLocation loc = EntityList.getKey(immediateSource);
                if (loc != null) damageTypeName = loc.toString();
                else return;
            } else {
                damageTypeName = source.damageType;
                blackListType = 2;
            }
        }

        damageTypeName = ConfigHandler.tweaks.adaptation.adaptationTypeOverrides.getOrDefault(damageTypeName, damageTypeName);
        if(damageTypeName.equals("NONE")) return;

        for (ItemStack stack : player.inventory.armorInventory) {
            if (!(stack.getItem() instanceof WeaponToolArmorBase)) continue;
            Adaptation adaptation = get(stack);
            if (adaptation == null) continue;

            boolean hasAdaptation = adaptation.hasAdaptation(damageTypeName);

            if (!isFireDamage) {
                //Try to add it if it doesn't exist yet
                if (!hasAdaptation) hasAdaptation = adaptation.tryAddAdaptation(damageTypeName, player.getRNG(), blackListType);

                if (hasAdaptation) {
                    //Try to increase the adaptation
                    adaptation.tryIncreaseAdaptation(damageTypeName, player.getRNG());
                }
            }

            // Use existing adaptations (possibly with reduced effectiveness when burning)
            if (hasAdaptation)
                reductionAmount += adaptation.getReduction(damageTypeName);
        }

        // Apply reduction effectiveness multiplier when burning
        if (isFireDamage && ConfigHandler.tweaks.adaptation.burningAdaptationEffectiveness < 1.0)
            reductionAmount *= (float) ConfigHandler.tweaks.adaptation.burningAdaptationEffectiveness;

        event.setAmount(Math.max(amount * (1 - reductionAmount), 0.0F));

        if (immediateSource instanceof EntityLivingBase && SRPConfig.armorCoth)
            SRPPotions.applyStackPotion(SRPPotions.COTH_E, (EntityLivingBase) immediateSource, 400, 2);
    }
}
