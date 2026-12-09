package srpmixins.mixin.vanilla;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EnumCreatureAttribute;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.EnchantmentConfig;
import srpmixins.util.ParasiteCreatureAttribute;
import srpmixins.util.SupportsLatestSRP;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SupportsLatestSRP
@Mixin(EnumCreatureAttribute.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EnchantmentConfig.SlicerConfig.DIR, defaultEnabled = true,
        name = EnchantmentConfig.SlicerConfig.PARASITE_SLICER_ENABLED
)
public abstract class EnumCreatureAttributeMixin {
    @SuppressWarnings("target")
    @Shadow @Final @Mutable private static EnumCreatureAttribute[] $VALUES;
    @Invoker("<init>") private static EnumCreatureAttribute srpmixins_invokeInit(String internalName, int internalId){ throw new AssertionError("SRPMixins couldn't find constructor for EnumCreatureAttribute");}

    static {
        ParasiteCreatureAttribute.PARASITE = srpmixins$addParasiteCreatureAttribute();
    }

    @Unique
    private static EnumCreatureAttribute srpmixins$addParasiteCreatureAttribute(){
        List<EnumCreatureAttribute> variants = new ArrayList<>(Arrays.asList($VALUES));
        EnumCreatureAttribute newEnumCreatureAttribute = srpmixins_invokeInit("PARASITE", variants.get(variants.size()-1).ordinal()+1);
        variants.add(newEnumCreatureAttribute);
        $VALUES = variants.toArray(new EnumCreatureAttribute[0]);
        return newEnumCreatureAttribute;
    }
}
