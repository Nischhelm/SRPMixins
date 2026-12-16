package srpmixins.mixin.modcompat.srpdeepseadanger.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

//Points from Rekin/Ryba kills (Deep Sea Danger for SRP 1.10+ only)
@Pseudo
@SRPVersions(since = "1.10.0")
@Mixin(targets = {
        "energon.srpdeepseadanger.entity.monster.inborn.EntityRekin",
        "energon.srpdeepseadanger.entity.monster.inborn.EntityRyba"
})
public abstract class EntityRekinRybaMixin extends Entity {
    public EntityRekinRybaMixin(World worldIn) {
        super(worldIn);
    }

    @WrapOperation(
            method = {"onKillEntity", "func_70074_a"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;I)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap = false
    )
    private SRPSaveData srpmixins_useCustomPhases(World world, int id, Operation<SRPSaveData> original){
        return SRPSaveDataInterface.get(world, null, this.getPosition(), EnumSRPSaveDataMethod.ADD_POINTS);
    }
}
