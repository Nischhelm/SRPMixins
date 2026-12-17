package srpmixins.mixin.modcompat.srpextra.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//SRPExtra for SRP 1.10+ moved the infected enderman water weakness from EntityInject.onEntityUpdate into this AI
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(targets = "energon.srpextra.entity.ai.SRPEAI_InfEndermanWaterWeak")
public abstract class SRPEAI_InfEndermanWaterWeakMixin {
    @Shadow(remap = false) @Final public EntityParasiteBase parasite;

    @WrapOperation(
            method = {"shouldExecute", "func_75250_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original){
        return SRPSaveDataInterface.get(world, null, this.parasite.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }
}
