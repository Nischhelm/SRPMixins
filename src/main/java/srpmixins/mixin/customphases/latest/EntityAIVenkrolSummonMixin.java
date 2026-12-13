package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.10")
@Mixin(EntityAIVenkrolSummon.class)
public abstract class EntityAIVenkrolSummonMixin {
    @Shadow(remap = false) @Final private EntityPStationaryArchitect parentEntity;

    @WrapOperation(
            method = "getCooldown",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original) {
        return SRPSaveDataInterface.get(world, null, this.parentEntity.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }
}
