package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//@Pseudo as WeaponToolRangeBase and WeaponToolArmorBase only exist in SRP 1.10+, which also means the target method isn't remapped, so both names are listed
@Pseudo
@SRPVersions(since = "1.10.9")
@Mixin(value = WeaponToolMeleeBase.class, targets = {
        "com.dhanantry.scapeandrunparasites.item.tool.WeaponToolRangeBase",
        "com.dhanantry.scapeandrunparasites.item.tool.WeaponToolArmorBase"
})
public abstract class WeaponToolMixin {
    @WrapOperation(
            method = {"onUpdate", "func_77663_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;", remap = false),
            remap = false
    )
    private SRPSaveData srpmixins_getPlayerData(World world, int id, Operation<SRPSaveData> original, @Local(argsOnly = true) Entity entity) {
        return SRPSaveDataInterface.get(world, entity instanceof EntityPlayer ? (EntityPlayer) entity : null, entity.getPosition(), EnumSRPSaveDataMethod.GET_PHASE);
    }
}
