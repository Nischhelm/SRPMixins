package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.entity.tile.TileEntityDod;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.InfestationFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(TileEntityDod.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationFixes.DIR, defaultEnabled = true,
        name = InfestationFixes.FIX_INFINITE_DISPATCHERS
)
public abstract class InfiniteDispatcherFix extends TileEntity {
    @Inject(
            method = "update",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Z", shift = At.Shift.AFTER)
    )
    private void srpmixins_fixInfiniteDispatchers(CallbackInfo ci){
        invalidate();
    }
}
