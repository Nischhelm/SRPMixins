package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.config.ConfigHandler;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPWorldData.class)
public abstract class NodeDistancePerDim {
    @Unique private Integer srpmixins$dimension = null;

    @ModifyReturnValue(method = "get", at = @At("RETURN"), remap = false)
    private static SRPWorldData srpmixins_storeDimension(SRPWorldData data, World world) {
        if (data != null && !world.isRemote) ((NodeDistancePerDim) (Object) data).srpmixins$dimension = world.provider.getDimension();
        return data;
    }

    @ModifyExpressionValue(
            method = "canNodeBeMade",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigWorld;minimumDistanceBetweenNodes:I", remap = false),
            remap = false
    )
    private int srpmixins_perDimDistance(int original) {
        if (this.srpmixins$dimension == null) return original;
        Integer override = ConfigHandler.tweaks.parabiome.minNodeDistancePerDim.get(this.srpmixins$dimension);
        return override != null ? override : original;
    }
}
