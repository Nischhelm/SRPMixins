package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.world.BlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.OnlyLatestSRP;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

@OnlyLatestSRP
@Mixin(SRPEventHandlerBus.class)
public abstract class SRPEventHandlerBusMixin {
    @WrapOperation(
            method = "cropGrow",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_crops(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) BlockEvent.CropGrowEvent.Pre event) {
        return SRPSaveDataInterface.get(world, null, event.getPos(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "entityHeal",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_heal(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) LivingHealEvent event) {
        return SRPSaveDataInterface.get(world, null, event.getEntity().getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "playerFishing",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_fishing(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) ItemFishedEvent event) {
        return SRPSaveDataInterface.get(world, event.getEntityPlayer(), null, EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "writeCOTHTag",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_coth(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityLivingBase entity) {
        return SRPSaveDataInterface.get(world, null, entity.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "setNewParasiteTask",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_newParasite(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) EntityParasiteBase entity) {
        return SRPSaveDataInterface.get(world, null, entity.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "setLoot",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_loot(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) LivingDropsEvent event) {
        return SRPSaveDataInterface.get(world, null, event.getEntity().getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }

    @WrapOperation(
            method = "playerUp",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData_wakeUp(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) PlayerWakeUpEvent event) {
        return SRPSaveDataInterface.get(world, event.getEntityPlayer(), null, EnumSRPSaveDataMethod.GET_PHASE);
    }
}
