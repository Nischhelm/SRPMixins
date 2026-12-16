package srpmixins.mixin.modcompat.hordes;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.smileycorp.atlas.api.data.DataType;
import net.smileycorp.hordes.config.data.DataRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.modcompat.HordesCompatConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(DataRegistry.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = HordesCompatConfig.DIR, defaultEnabled = true,
        name = HordesCompatConfig.REGISTER_CONDITIONS_VALUEGETTERS
)
@MixinConfig.CompatHandling(
        modid = "hordes",
        desired = true,
        reason = "Fixes value getters without \"value\", only needed for The Hordes before 1.6.3d",
        warnIngame = false,
        targetVersionRange = "[,1.6.3d)"
)
public abstract class DataRegistryMixin {
    @ModifyExpressionValue(
            method = "readValue",
            at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonObject;has(Ljava/lang/String;)Z", ordinal = 1),
            remap = false
    )
    private static boolean srpmixins_allowEmptyValueGetters(boolean original, DataType<?> type, JsonObject json){
        if(original) return true;

        Tags.LOGGER.info("SRPMixins caught and fixed an issue of Hordes where ValueGetters couldn't be defined without a \"value\" for value getter {}", json.get("name").toString());
        return true;
    }
}
