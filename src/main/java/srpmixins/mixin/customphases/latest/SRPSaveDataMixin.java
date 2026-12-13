package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.Tuple;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.network.PhaseWarningOverhaul;
import srpmixins.util.OnlyLatestSRP;
import srpmixins.util.VectorPointsLatest;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

import java.util.UUID;

@OnlyLatestSRP
@Mixin(SRPSaveData.class)
public abstract class SRPSaveDataMixin implements SRPSaveDataInterface {
    @Unique private UUID srpmixins$playerUUID;
    //Set on player data. Dislodgements and vectors stay dimension wide, player data takes them from here
    @Unique private SRPSaveData srpmixins$globalData;

    @Shadow(remap = false) private void createData(World world, int id) {}
    @Shadow(remap = false) public abstract int getEIVHealth(int id);
    @Shadow(remap = false) public abstract int getEIVArea(int id);
    @Shadow(remap = false) public abstract void setEIVHealthArea(int id, int health, int area);
    @Shadow(remap = false) public abstract void addUpdateNumber(int in);
    @Shadow(remap = false) public abstract int getUpdateNumber(int id);

    public void srpmixins$setUUID(UUID uuid){
        this.srpmixins$playerUUID = uuid;
    }

    public UUID srpmixins$getUUID(){
        return this.srpmixins$playerUUID;
    }

    //Data of SRPMixins 2.8.5 and older only exists with SRP 1.9.21
    public boolean srpmixins$getIsLegacy(){
        return false;
    }

    public void srpmixins$setIsLegacy(){}

    @Unique
    private SRPSaveData srpmixins$getGlobal() {
        return this.srpmixins$globalData != null ? this.srpmixins$globalData : (SRPSaveData) (Object) this;
    }

    @Override
    public SRPSaveData srpmixins$getByPlayer(World world, UUID playerUUID) {
        SRPSaveData global = this.srpmixins$getGlobal();
        if(playerUUID == null) {
            if(ConfigHandler.debug.playerPhaseDebugMode)
                Tags.LOGGER.warn("SRPMixins Debug Mode: getByPlayer didnt find player");
            return global;
        }

        MapStorage storage = world.getMapStorage();
        String dataName = "srparasites_global_data" + playerUUID;
        SRPSaveData instancePlayer = (SRPSaveData) storage.getOrLoadData(SRPSaveData.class, dataName);
        boolean isNew = instancePlayer == null;
        if(isNew) {
            Tags.LOGGER.info("Creating new SRPSaveData for player {}", playerUUID);
            instancePlayer = new SRPSaveData(dataName);
            storage.setData(dataName, instancePlayer);
        }

        SRPSaveDataMixin playerData = (SRPSaveDataMixin) (Object) instancePlayer;
        playerData.srpmixins$playerUUID = playerUUID;
        playerData.srpmixins$globalData = global;
        //Starting phases, points, generations and locked parasites, same as for the global data
        if(isNew) playerData.createData(world, world.provider.getDimension());

        return instancePlayer;
    }

    @Override
    public SRPSaveData srpmixins$getByBlock(World world, BlockPos blockPos) {
        if(!world.playerEntities.isEmpty()) {
            if (blockPos != null) {
                EntityPlayer player = SRPSaveDataInterface.getClosestPlayer(world, blockPos);
                if (player != null) return srpmixins$getByPlayer(world, player.getUniqueID());
                else if(ConfigHandler.debug.playerPhaseDebugMode)
                    Tags.LOGGER.warn("SRPMixins Debug Mode: getByBlock didnt find player {}", blockPos);
            } else if(ConfigHandler.debug.playerPhaseDebugMode)
                Tags.LOGGER.warn("SRPMixins Debug Mode: getByBlock didnt find blockpos");
        }
        return this.srpmixins$getGlobal();
    }

    @WrapMethod(method = "getEIVHealth", remap = false)
    private int srpmixins_globalVectorHealth(int id, Operation<Integer> original) {
        if(this.srpmixins$globalData == null) return original.call(id);
        return ((SRPSaveDataMixin) (Object) this.srpmixins$globalData).getEIVHealth(id);
    }

    @WrapMethod(method = "getEIVArea", remap = false)
    private int srpmixins_globalVectorArea(int id, Operation<Integer> original) {
        if(this.srpmixins$globalData == null) return original.call(id);
        return ((SRPSaveDataMixin) (Object) this.srpmixins$globalData).getEIVArea(id);
    }

    @WrapMethod(method = "setEIVHealthArea", remap = false)
    private void srpmixins_globalVectorHealthArea(int id, int health, int area, Operation<Void> original) {
        if(this.srpmixins$globalData == null) original.call(id, health, area);
        else ((SRPSaveDataMixin) (Object) this.srpmixins$globalData).setEIVHealthArea(id, health, area);
    }

    @WrapMethod(method = "addUpdateNumber", remap = false)
    private void srpmixins_globalVectorDay(int in, Operation<Void> original) {
        if(this.srpmixins$globalData == null) original.call(in);
        else ((SRPSaveDataMixin) (Object) this.srpmixins$globalData).addUpdateNumber(in);
    }

    @WrapMethod(method = "getUpdateNumber", remap = false)
    private int srpmixins_globalVectorDays(int id, Operation<Integer> original) {
        if(this.srpmixins$globalData == null) return original.call(id);
        return ((SRPSaveDataMixin) (Object) this.srpmixins$globalData).getUpdateNumber(id);
    }

    //Daily vector points also go to every player in the dimension, calculated with their own phase
    @WrapOperation(
            method = "addUpdateNumber",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZZI)Z"),
            remap = false
    )
    private boolean srpmixins_vectorPointsToPlayers(SRPSaveData data, int dimId, int points, boolean plus, World world, boolean canChangePhase, boolean isFromSleep, int srcId, Operation<Boolean> original) {
        boolean result = original.call(data, dimId, points, plus, world, canChangePhase, isFromSleep, srcId);
        if(!CustomPhaseModes.playerPhases() || world == null) return result;

        int vectorHealth = this.getEIVHealth(dimId);
        for(EntityPlayer player : world.playerEntities) {
            if(player.isSpectator()) continue;
            SRPSaveData playerData = this.srpmixins$getByPlayer(world, player.getUniqueID());
            int playerPoints = VectorPointsLatest.getDailyPoints(vectorHealth, playerData.getEvolutionPhase(dimId));
            original.call(playerData, dimId, playerPoints, plus, world, canChangePhase, isFromSleep, srcId);
        }
        return result;
    }

    @WrapWithCondition(
            method = "checkKills",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;alertAllPlayerDim(Lnet/minecraft/world/World;Ljava/lang/String;I)V"),
            remap = false
    )
    private boolean srpmixins_sendWarningToOnePlayer(World world, String message, int warning){
        PhaseWarningOverhaul.alertOnePlayer(world, this.srpmixins$playerUUID, message, warning);
        return false;
    }

    @WrapWithCondition(
            method = "checkForUnlock",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;alertAllPlayerSer(Lnet/minecraft/world/World;Ljava/lang/String;)V"),
            remap = false
    )
    private boolean srpmixins_sendParaUnlockMessageToOnePlayer(World world, String message, @Local Tuple<Byte, Integer> phaseAndParaId) {
        PhaseWarningOverhaul.sendUnlockMessage(world, this.srpmixins$playerUUID, message, phaseAndParaId.getSecond());
        return false;
    }

    //Phase change music and client phase
    @WrapOperation(
            method = "setEvolutionPhase",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendToDimension(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;I)V"),
            remap = false
    )
    private void srpmixins_sendPhaseToOnePlayer(SimpleNetworkWrapper network, IMessage message, int dimId, Operation<Void> original, @Local(argsOnly = true) World world) {
        if(this.srpmixins$playerUUID == null || world == null) {
            original.call(network, message, dimId);
            return;
        }
        EntityPlayer player = world.getPlayerEntityByUUID(this.srpmixins$playerUUID);
        if(player instanceof EntityPlayerMP) network.sendTo(message, (EntityPlayerMP) player);
    }
}
