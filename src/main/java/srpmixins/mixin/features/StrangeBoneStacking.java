package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.init.SRPItems;
import com.dhanantry.scapeandrunparasites.item.ItemBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SRPVersions;

//By nischhelm / RLMixins, modified
// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPItems.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.MAKE_STRANGE_BONES_STACK_TO_16
)
public abstract class StrangeBoneStacking {

    @WrapOperation(
            method="init",
            at= @At(value = "NEW", target = "(Ljava/lang/String;IB)Lcom/dhanantry/scapeandrunparasites/item/ItemBase;"),
            remap = false
    )
    private static ItemBase srpmixins_strangeBonesStackToSixteen(String name, int maxStack, byte id, Operation<ItemBase> original){
        if(name.equals("bone")) maxStack = 16;
        return original.call(name, maxStack, id);
    }
}