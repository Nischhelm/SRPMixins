package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.block.BlockInfestedTrunk;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//@Pseudo as BlockParasiteSpreading and BlockFallingInfestedStain only exist in SRP 1.10+
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(value = BlockInfestedTrunk.class, targets = {
        "com.dhanantry.scapeandrunparasites.block.BlockParasiteSpreading",
        "com.dhanantry.scapeandrunparasites.block.BlockFallingInfestedStain"
})
public abstract class BlockInfestedRemovalMixin {
    @WrapOperation(
            method = "removedByPlayer",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityPlayer player) {
        return SRPSaveDataInterface.get(world, player, null, EnumSRPSaveDataMethod.ADD_POINTS);
    }
}
