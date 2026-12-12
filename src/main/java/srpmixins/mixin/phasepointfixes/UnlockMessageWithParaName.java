package srpmixins.mixin.phasepointfixes;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import java.util.UUID;
import net.minecraft.util.Tuple;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.PhasePointsConfig;
import srpmixins.network.PhaseWarningOverhaul;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

@SupportsLatestSRP
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PhasePointsConfig.DIR, defaultEnabled = true,
        name = PhasePointsConfig.ALLOW_PARASITE_NAME_IN_UNLOCK_MESSAGE
)
public abstract class UnlockMessageWithParaName {
    @WrapOperation(
            method = "checkForUnlock",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;alertAllPlayerSer(Ljava/lang/String;Lnet/minecraft/world/World;)V"),
            remap = false
    )
    private void srpmixins_allowParaName(String message, World world, Operation<Void> original, @Local(name = "id") int paraId){
        srpmixins$sendUnlockMessage(world, message, paraId);
    }

    @WrapOperation(
            method = "checkForUnlock",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;alertAllPlayerSer(Lnet/minecraft/world/World;Ljava/lang/String;)V"),
            remap = false
    )
    private void srpmixins_allowParaNameLatest(World world, String message, Operation<Void> original, @Local Tuple<Byte, Integer> phaseAndParaId){
        srpmixins$sendUnlockMessage(world, message, phaseAndParaId.getSecond());
    }

    @Unique
    private void srpmixins$sendUnlockMessage(World world, String message, int paraId){
        //SRPSaveDataInterface comes from the custom phase mixins, which don't apply with SRP 1.10+ yet
        UUID playerUUID = ConfigHandler.tweaks.phases.custom.isEnabled() && (Object) this instanceof SRPSaveDataInterface ? ((SRPSaveDataInterface) this).srpmixins$getUUID() : null;
        PhaseWarningOverhaul.sendUnlockMessage(world, playerUUID, message, paraId);
    }
}
