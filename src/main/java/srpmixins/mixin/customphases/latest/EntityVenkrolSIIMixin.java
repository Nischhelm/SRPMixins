package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.util.SRPVersions;

//The player closest to the dying nexus decides which dislodgements can start and pays for them
@SRPVersions(since = "1.10.9")
@Mixin(EntityVenkrolSII.class)
public abstract class EntityVenkrolSIIMixin extends Entity {
    public EntityVenkrolSIIMixin(World worldIn) {
        super(worldIn);
    }

    @ModifyArg(
            method = "onDeathDislo",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;setDisloWorldPhase(Lnet/minecraft/world/World;Lcom/dhanantry/scapeandrunparasites/world/dislodgement/DislodgementTrigger;Lnet/minecraft/util/math/BlockPos;)V"),
            index = 2,
            remap = false
    )
    private BlockPos srpmixins_dislodgementAtNexus(BlockPos pos) {
        return pos == null ? this.getPosition() : pos;
    }

    @ModifyArg(
            method = "onDeathDislo",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;setDisloWorldPhase(Lnet/minecraft/world/World;Ljava/util/ArrayList;DILnet/minecraft/util/math/BlockPos;)V"),
            index = 4,
            remap = false
    )
    private BlockPos srpmixins_dislodgementAtNexus_1_10_9(BlockPos pos) {
        return pos == null ? this.getPosition() : pos;
    }
}
