package srpmixins.mixin.spawning.summoningoverhaul;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.ISummonsByUUID;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as ParasiteSummon only exists in SRP 1.10+, which moved SummonM there from ParasiteEventEntity
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity",
        "com.dhanantry.scapeandrunparasites.util.spawn.ParasiteSummon"
})
public abstract class SummonMMixin {
    @WrapOperation(
            method = {
                    "SummonM(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;[Ljava/lang/String;ILnet/minecraft/entity/EntityLivingBase;)Z",
                    "SummonM(Lnet/minecraft/entity/EntityLivingBase;[Ljava/lang/String;IILnet/minecraft/entity/EntityLivingBase;)Z",
                    "SummonM(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;[Ljava/lang/String;IDDDLnet/minecraft/entity/EntityLivingBase;Z)Z"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityCanSummon;addID(II)V"),
            remap = false
    )
    private static void srpmixins_addByUUID(EntityCanSummon instance, int id, int points, Operation<Void> original, @Local EntityLiving entitySpawned){
        ((ISummonsByUUID) instance).srpmixins$addSummon(entitySpawned.getUniqueID(), points);
    }
}
