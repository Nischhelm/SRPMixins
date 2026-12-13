package srpmixins.util.adaptation;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import srpmixins.config.ConfigHandler;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Adaptations of a Living/Sentient armor piece, parsed from SRP's own NBT lists and written back on every change
 */
public class Adaptation {
    public static final String NAMES_KEY = "sprresistances"; //[sic]
    public static final String COUNTS_KEY = "sprresistancei";
    public static final String SENTIENT_KEY = "sprresistanceb";

    private final ItemStack stack;
    private final Map<String, Integer> trackedTypes = new LinkedHashMap<>();
    private final boolean isSentient;

    /** The NBT lists this was read from or last written to */
    @Nullable private NBTBase sourceNames;
    @Nullable private NBTBase sourceCounts;

    Adaptation(ItemStack stack, @Nullable NBTBase names, @Nullable NBTBase counts) {
        this.stack = stack;
        this.isSentient = ((WeaponToolArmorBase) stack.getItem()).canCall();
        this.sourceNames = names;
        this.sourceCounts = counts;

        if(!(names instanceof NBTTagList) || !(counts instanceof NBTTagList)) return;
        NBTTagList nameList = (NBTTagList) names;
        NBTTagList countList = (NBTTagList) counts;
        if(nameList.tagCount() != countList.tagCount()) return;

        boolean droppedNull = false;
        for(int i = 0; i < nameList.tagCount(); i++) {
            String name = nameList.getCompoundTagAt(i).getString("resistance" + i);
            if(name.isEmpty() && ConfigHandler.fixes.adaptation.fixNullAdaptation) {
                droppedNull = true;
                continue;
            }
            this.trackedTypes.put(name, countList.getCompoundTagAt(i).getInteger("resistance" + i));
        }
        if(droppedNull) this.save();
    }

    boolean isReadFrom(@Nullable NBTBase names, @Nullable NBTBase counts) {
        return this.sourceNames == names && this.sourceCounts == counts;
    }

    private int damageCap() { return this.isSentient ? SRPConfig.sentientDamageCap : SRPConfig.livingDamageCap; }
    private int pointCap() { return this.isSentient ? SRPConfig.sentientPointCap : SRPConfig.livingPointCap; }
    private double learnChance() { return this.isSentient ? SRPConfig.sentientChanceLe : SRPConfig.livingChanceLe; }
    private float reductionPerPoint() { return this.isSentient ? SRPConfig.sentientPointReduction : SRPConfig.livingPointReduction; }

    public boolean hasAdaptation(String damageTypeName) {
        return this.trackedTypes.containsKey(damageTypeName);
    }

    public boolean tryAddAdaptation(String damageTypeName, Random rand, byte blacklistType) {
        if(this.trackedTypes.size() >= this.damageCap()) return false;
        if(rand.nextDouble() >= this.learnChance()) return false;
        if(isBlacklisted(damageTypeName, blacklistType)) return false;

        this.trackedTypes.put(damageTypeName, 0);
        this.save();
        return true;
    }

    public void tryIncreaseAdaptation(String damageTypeName, Random rand) {
        if(rand.nextDouble() >= this.learnChance()) return;
        this.trackedTypes.merge(damageTypeName, 1, Integer::sum);
        this.save();
    }

    public float getReduction(String damageTypeName) {
        return this.reductionPerPoint() * Math.min(this.trackedTypes.get(damageTypeName), this.pointCap());
    }

    public void resetAdaptations() {
        this.trackedTypes.clear();
        this.save();
    }

    /**
     * Removes all adaptations from the given ItemStack's NBT, any cached parsed adaptations get replaced on next access
     */
    public static void removeAdaptations(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if(tag == null) return;
        tag.removeTag(NAMES_KEY);
        tag.removeTag(COUNTS_KEY);
        tag.removeTag(SENTIENT_KEY);
    }

    private static boolean isBlacklisted(String damage, byte type) {
        switch (type) {
            case 0:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.armorDamageTypeBlackListMob, SRPConfig.armorDamageTypeBlackListWhite))
                    return true;
                if(ConfigHandler.fixes.adaptation.fixBlacklistCheck)
                    break;
            case 2:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.armorDamageTypeBlackListElse, SRPConfig.armorDamageTypeBlackListWhite))
                    return true;
        }
        return false;
    }

    private void save() {
        NBTTagCompound tag = this.stack.getTagCompound();
        if(this.trackedTypes.isEmpty()) {
            this.sourceNames = null;
            this.sourceCounts = null;
            if(tag == null) return;
            tag.removeTag(NAMES_KEY);
            tag.removeTag(COUNTS_KEY);
            tag.removeTag(SENTIENT_KEY);
            if(tag.isEmpty()) this.stack.setTagCompound(null);
            return;
        }
        if(tag == null) {
            tag = new NBTTagCompound();
            this.stack.setTagCompound(tag);
        }
        writeLists(tag, this.trackedTypes);
        this.sourceNames = tag.getTag(NAMES_KEY);
        this.sourceCounts = tag.getTag(COUNTS_KEY);
    }

    /**
     * Writes the given adaptations in SRP's format. SRP's sentient flag is left out as it can be wrong for evolved armor, without it SRP uses the item's own
     */
    static void writeLists(NBTTagCompound tag, Map<String, Integer> adaptations) {
        NBTTagList names = new NBTTagList();
        NBTTagList counts = new NBTTagList();
        int i = 0;
        for(Map.Entry<String, Integer> entry : adaptations.entrySet()) {
            NBTTagCompound name = new NBTTagCompound();
            name.setString("resistance" + i, entry.getKey());
            names.appendTag(name);
            NBTTagCompound count = new NBTTagCompound();
            count.setInteger("resistance" + i, entry.getValue());
            counts.appendTag(count);
            i++;
        }
        tag.setTag(NAMES_KEY, names);
        tag.setTag(COUNTS_KEY, counts);
        tag.removeTag(SENTIENT_KEY);
    }
}
