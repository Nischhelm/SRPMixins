package srpmixins.mixin.vanilla;

import com.google.gson.JsonObject;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.JsonUtils;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.ItemTweaks;
import srpmixins.config.providers.LootPoolProvider;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(ForgeHooks.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ItemTweaks.DIR, defaultEnabled = false,
        name = ItemTweaks.USE_VANILLA_LOOT_TABLES
)
public abstract class ReadLootNameMixin {
    @Inject(
            method = "readPoolName",
            at = @At(value = "HEAD"),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_dontRequireContextWhenParsingFromSRPMixinsConfig(JsonObject json, CallbackInfoReturnable<String> cir){
        if(LootPoolProvider.readingFromSRPMixinsConfig.get())
            cir.setReturnValue(JsonUtils.getString(json, "name"));
    }

    @Inject(
            method = "readLootEntryName",
            at = @At(value = "HEAD"),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_dontRequireContextWhenParsingFromSRPMixinsConfig(JsonObject json, String type, CallbackInfoReturnable<String> cir){
        if(LootPoolProvider.readingFromSRPMixinsConfig.get())
            if("empty".equals(type))
                cir.setReturnValue("empty");
            else
                cir.setReturnValue(JsonUtils.getString(json, "name"));
    }
}
