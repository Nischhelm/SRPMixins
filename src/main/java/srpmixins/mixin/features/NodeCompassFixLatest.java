package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.ItemTweaks;
import srpmixins.util.NodeCompassHelper;
import srpmixins.util.SRPVersions;

//@Pseudo as this class doesn't exist in SRP 1.9.21
@Pseudo
@SRPVersions(since = "1.10.0")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.item.CompassNode")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ItemTweaks.DIR, defaultEnabled = true,
        name = ItemTweaks.NODE_COMPASS_MAX_DISTANCE,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class NodeCompassFixLatest {
    @WrapOperation(
            method = "getOrigin",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPWorldData;nearestHeartAgePosition(Lnet/minecraft/util/math/BlockPos;I)Lnet/minecraft/util/math/BlockPos;"),
            remap = false
    )
    private BlockPos srpmixins_fixNodeCompass(SRPWorldData instance, BlockPos currentPos, int zeroAnyway, Operation<BlockPos> original){
        if(instance.getNodes("x").isEmpty()) return null;
        if(ConfigHandler.tweaks.items.nodeCompassMaxDist.length != 3) return original.call(instance, currentPos, zeroAnyway);
        return NodeCompassHelper.nearestNodeInRange(instance, currentPos, age -> NodeCompassHelper.convertDayToAgeNodeLatest(instance, age));
    }
}
