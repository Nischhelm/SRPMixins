package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.block.BlockBase;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.util.SRPVersions;

//The player breaking a parasite block decides which dislodgements can start and pays for them
//@Pseudo as BlockParasiteCactus and BlockFallingBase only exist in SRP 1.10+
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(value = BlockBase.class, targets = {
        "com.dhanantry.scapeandrunparasites.block.BlockParasiteCactus",
        "com.dhanantry.scapeandrunparasites.block.BlockFallingBase"
})
public abstract class BlockBreakDislodgementMixin {
    @ModifyArg(
            method = "removedByPlayer",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;setDisloWorldPhase(Lnet/minecraft/world/World;Lcom/dhanantry/scapeandrunparasites/world/dislodgement/DislodgementTrigger;Lnet/minecraft/util/math/BlockPos;)V"),
            index = 2,
            remap = false
    )
    private BlockPos srpmixins_dislodgementAtPlayer(BlockPos pos, @Local(argsOnly = true) EntityPlayer player) {
        return pos == null ? player.getPosition() : pos;
    }

    @ModifyArg(
            method = "removedByPlayer",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;setDisloWorldPhase(Lnet/minecraft/world/World;Ljava/util/ArrayList;DILnet/minecraft/util/math/BlockPos;)V"),
            index = 4,
            remap = false
    )
    private BlockPos srpmixins_dislodgementAtPlayer_1_10_9(BlockPos pos, @Local(argsOnly = true) EntityPlayer player) {
        return pos == null ? player.getPosition() : pos;
    }
}
