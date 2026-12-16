package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.network.SRPPacketFog;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.handlers.FogDensityHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.PER_PLAYER_PARASITIC_BIOME_FOG
)
public abstract class BiomeFogFix {
    @Shadow(remap = false) public static float fog;

    @WrapWithCondition(
            method = "playerTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendTo(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;Lnet/minecraft/entity/player/EntityPlayerMP;)V"),
            remap = false
    )
    private boolean srpmixins_dontSendOriginalPacket(SimpleNetworkWrapper instance, IMessage message, EntityPlayerMP player){
        return !(message instanceof SRPPacketFog);
    }

    @ModifyExpressionValue(
            method = "playerTick",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventWorld;canBiomeStillExist(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)I"),
            remap = false
    )
    private int srpmixins_handleBiomeFogPerPlayer(int original, @Local boolean isParaBiome, @Local EntityPlayer player){
        UUID playerUUID = player.getUniqueID();
        float playerFog = FogDensityHandler.getDensity(playerUUID);
        float maxFog = FogDensityHandler.maxDensity(player.world);
        float target = original < 1 && !isParaBiome ? 0.0F : maxFog;
        float stepBase = Math.max(maxFog, SRPConfigWorld.biomeFogDensity);
        if (playerFog > target) {
            //Reduce fog down to the target
            playerFog = stepBase > 0.0F ? Math.max(playerFog - stepBase / 75, target) : target;
            SRPMain.network.sendTo(new SRPPacketFog(playerFog), (EntityPlayerMP) player);
            FogDensityHandler.setDensity(playerUUID, playerFog);
        } else if (playerFog < target) {
            //Increase fog up to the target
            playerFog = Math.min(playerFog + maxFog / 128, target);
            SRPMain.network.sendTo(new SRPPacketFog(playerFog), (EntityPlayerMP) player);
            FogDensityHandler.setDensity(playerUUID, playerFog);
        }

        return original;
    }

    @WrapOperation(
            method = "playerTick",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"),
            remap = false
    )
    private float srpmixins_dontChangeFog_max(float a, float b, Operation<Float> original){
        //This is just for single player if the config values are changed, doesn't matter for multi
        return fog;
    }

    @WrapOperation(
            method = "playerTick",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(FF)F"),
            remap = false
    )
    private float srpmixins_dontChangeFog_min(float a, float b, Operation<Float> original){
        //This is just for single player if the config values are changed, doesn't matter for multi
        return fog;
    }
}
