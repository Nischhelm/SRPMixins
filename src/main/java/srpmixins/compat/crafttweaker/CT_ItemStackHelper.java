package srpmixins.compat.crafttweaker;

import com.dhanantry.scapeandrunparasites.init.SRPItems;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IItemStack;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import srpmixins.Tags;
import srpmixins.util.adaptation.Adaptation;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass(Tags.MODID + ".StackHelper")
@SuppressWarnings("unused")
public class CT_ItemStackHelper {
    @ZenMethod
    @ZenDoc("Removes all Adaptation properties from a provided ItemStack containing Living/Sentient Armor")
    private void removeAdaptation(IItemStack cstack){
        ItemStack stack = (ItemStack) cstack.getInternal();
        if(!(stack.getItem() instanceof ItemArmor)) return;
        ItemArmor.ArmorMaterial mat = ((ItemArmor)stack.getItem()).getArmorMaterial();
        if(mat != SRPItems.ARMOR_LIVING && mat != SRPItems.ARMOR_SENTIENT) return;

        Adaptation.removeAdaptations(stack);
    }
}
