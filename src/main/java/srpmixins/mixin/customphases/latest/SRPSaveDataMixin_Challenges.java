package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//Difficulty and Vanilla mode are world settings, so all data takes them from the dimension's data.
@SRPVersions(since = "1.10.11")
@Mixin(SRPSaveData.class)
public abstract class SRPSaveDataMixin_Challenges {
    @Shadow(remap = false) private int choice;
    @Shadow(remap = false) private boolean vanillaWorld;

    @Unique
    private SRPSaveData srpmixins$getWorldSettings() {
        SRPSaveData data = (SRPSaveData) (Object) this;
        SRPSaveData target;
        while ((target = ((SRPSaveDataInterface) data).srpmixins$getForwardTarget()) != null) data = target;
        return data;
    }

    @WrapOperation(
            method = {"getChoice", "getSpawnStatBonus", "setTotalKills(IIZLnet/minecraft/world/World;ZZI)Z", "getGenerationNeededTime(B)I"},
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;choice:I", opcode = Opcodes.GETFIELD),
            remap = false
    )
    private int srpmixins_worldDifficulty(SRPSaveData data, Operation<Integer> original) {
        return ((SRPSaveDataMixin_Challenges) (Object) this.srpmixins$getWorldSettings()).choice;
    }

    @WrapOperation(
            method = {"isVanillaWorld", "getSpawnStatBonus", "setTotalKills(IIZLnet/minecraft/world/World;ZZI)Z", "getGenerationNeededTime(B)I"},
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;vanillaWorld:Z", opcode = Opcodes.GETFIELD),
            remap = false
    )
    private boolean srpmixins_worldVanillaMode(SRPSaveData data, Operation<Boolean> original) {
        return ((SRPSaveDataMixin_Challenges) (Object) this.srpmixins$getWorldSettings()).vanillaWorld;
    }
}
