package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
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
import srpmixins.capability.chunkphases.ChunkPhasesUtil;
import srpmixins.config.ConfigHandler;
import srpmixins.network.PhaseWarningOverhaul;
import srpmixins.util.VectorPointsLatest;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.customphasemechanics.SRPWorldDataVectors;

import java.util.List;
import java.util.UUID;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.9")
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
    @Shadow(remap = false) private void checkForUnlock(byte phase, int dimId, World world) {}
    @Shadow(remap = false) public abstract boolean checkParasiteID(int paraId);
    @Shadow(remap = false) public abstract List<Integer> getLockedList();
    @Shadow(remap = false) public abstract boolean unlockParasite(int paraId);
    @Shadow(remap = false) public abstract void unlockAllParasite();
    @Shadow(remap = false) public abstract void resetLock();
    @Shadow(remap = false) public abstract void setGaining(boolean canGain, int id);
    @Shadow(remap = false) public abstract boolean getCanGain(int id);
    @Shadow(remap = false) public abstract void setLoss(boolean cantLose, int id);
    @Shadow(remap = false) public abstract boolean getCanLoss(int id);
    @Shadow(remap = false) public abstract int getNumberIDDataSpawn(int id);
    @Shadow(remap = false) public abstract void addNumberIDDataSpawn(int id);
    @Shadow(remap = false) public abstract void setGeneration(byte generation, int id);
    @Shadow(remap = false) public abstract byte getGeneration(int id);
    @Shadow(remap = false) public abstract void setGenerationTime(int time, int id);
    @Shadow(remap = false) public abstract int getGenerationTime(int id);
    @Shadow(remap = false) public abstract int getGenerationNeededTime(World world, int id);
    @Shadow(remap = false) public abstract boolean checkGeneration(int id, World world);
    @Shadow(remap = false) public abstract boolean[] getGeneModi(int id);
    @Shadow(remap = false) public abstract float[] getGeneModi2(int id);
    @Shadow(remap = false) public abstract int getDeveLevel();
    @Shadow(remap = false) public abstract int getChoice();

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

    @Override
    public void srpmixins$checkForUnlock(byte phase, int dimId, World world) {
        this.checkForUnlock(phase, dimId, world);
    }

    @Override
    public SRPSaveData srpmixins$getForwardTarget() {
        return this.srpmixins$globalData;
    }

    @Override
    public boolean srpmixins$forwardsPlayerState() {
        return false;
    }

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

    //Dimension wide: vectors, dislodgements are forwarded in SRPSaveDataMixin_Dislodgements and _DislodgementCodes
    @WrapMethod(method = "getEIVHealth", remap = false)
    private int srpmixins_forward_getEIVHealth(int id, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getForwardTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getEIVHealth(id);
    }

    @WrapMethod(method = "getEIVArea", remap = false)
    private int srpmixins_forward_getEIVArea(int id, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getForwardTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getEIVArea(id);
    }

    @WrapMethod(method = "setEIVHealthArea", remap = false)
    private void srpmixins_forward_setEIVHealthArea(int id, int health, int area, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getForwardTarget();
        if(target == null) original.call(id, health, area);
        else ((SRPSaveDataMixin) (Object) target).setEIVHealthArea(id, health, area);
    }

    @WrapMethod(method = "addUpdateNumber", remap = false)
    private void srpmixins_forward_addUpdateNumber(int in, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getForwardTarget();
        if(target == null) original.call(in);
        else ((SRPSaveDataMixin) (Object) target).addUpdateNumber(in);
    }

    @WrapMethod(method = "getUpdateNumber", remap = false)
    private int srpmixins_forward_getUpdateNumber(int id, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getForwardTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getUpdateNumber(id);
    }

    //Only forwarded from chunk and combined data, player data has its own
    @WrapMethod(method = "checkParasiteID", remap = false)
    private boolean srpmixins_forward_checkParasiteID(int paraId, Operation<Boolean> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(paraId);
        else return ((SRPSaveDataMixin) (Object) target).checkParasiteID(paraId);
    }

    @WrapMethod(method = "getLockedList", remap = false)
    private List<Integer> srpmixins_forward_getLockedList(Operation<List<Integer>> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call();
        else return ((SRPSaveDataMixin) (Object) target).getLockedList();
    }

    @WrapMethod(method = "unlockParasite", remap = false)
    private boolean srpmixins_forward_unlockParasite(int paraId, Operation<Boolean> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(paraId);
        else return ((SRPSaveDataMixin) (Object) target).unlockParasite(paraId);
    }

    @WrapMethod(method = "unlockAllParasite", remap = false)
    private void srpmixins_forward_unlockAllParasite(Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call();
        else ((SRPSaveDataMixin) (Object) target).unlockAllParasite();
    }

    @WrapMethod(method = "resetLock", remap = false)
    private void srpmixins_forward_resetLock(Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call();
        else ((SRPSaveDataMixin) (Object) target).resetLock();
    }

    @WrapMethod(method = "setGaining", remap = false)
    private void srpmixins_forward_setGaining(boolean canGain, int id, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call(canGain, id);
        else ((SRPSaveDataMixin) (Object) target).setGaining(canGain, id);
    }

    @WrapMethod(method = "getCanGain", remap = false)
    private boolean srpmixins_forward_getCanGain(int id, Operation<Boolean> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getCanGain(id);
    }

    @WrapMethod(method = "setLoss", remap = false)
    private void srpmixins_forward_setLoss(boolean cantLose, int id, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call(cantLose, id);
        else ((SRPSaveDataMixin) (Object) target).setLoss(cantLose, id);
    }

    @WrapMethod(method = "getCanLoss", remap = false)
    private boolean srpmixins_forward_getCanLoss(int id, Operation<Boolean> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getCanLoss(id);
    }

    @WrapMethod(method = "getNumberIDDataSpawn", remap = false)
    private int srpmixins_forward_getNumberIDDataSpawn(int id, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getNumberIDDataSpawn(id);
    }

    @WrapMethod(method = "addNumberIDDataSpawn", remap = false)
    private void srpmixins_forward_addNumberIDDataSpawn(int id, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call(id);
        else ((SRPSaveDataMixin) (Object) target).addNumberIDDataSpawn(id);
    }

    @WrapMethod(method = "setGeneration", remap = false)
    private void srpmixins_forward_setGeneration(byte generation, int id, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call(generation, id);
        else ((SRPSaveDataMixin) (Object) target).setGeneration(generation, id);
    }

    @WrapMethod(method = "getGeneration", remap = false)
    private byte srpmixins_forward_getGeneration(int id, Operation<Byte> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getGeneration(id);
    }

    @WrapMethod(method = "setGenerationTime", remap = false)
    private void srpmixins_forward_setGenerationTime(int time, int id, Operation<Void> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) original.call(time, id);
        else ((SRPSaveDataMixin) (Object) target).setGenerationTime(time, id);
    }

    @WrapMethod(method = "getGenerationTime", remap = false)
    private int srpmixins_forward_getGenerationTime(int id, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getGenerationTime(id);
    }

    @WrapMethod(method = "getGenerationNeededTime", remap = false)
    private int srpmixins_forward_getGenerationNeededTime(World world, int id, Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(world, id);
        else return ((SRPSaveDataMixin) (Object) target).getGenerationNeededTime(world, id);
    }

    @WrapMethod(method = "checkGeneration", remap = false)
    private boolean srpmixins_forward_checkGeneration(int id, World world, Operation<Boolean> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id, world);
        else return ((SRPSaveDataMixin) (Object) target).checkGeneration(id, world);
    }

    @WrapMethod(method = "getGeneModi", remap = false)
    private boolean[] srpmixins_forward_getGeneModi(int id, Operation<boolean[]> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getGeneModi(id);
    }

    @WrapMethod(method = "getGeneModi2", remap = false)
    private float[] srpmixins_forward_getGeneModi2(int id, Operation<float[]> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call(id);
        else return ((SRPSaveDataMixin) (Object) target).getGeneModi2(id);
    }

    @WrapMethod(method = "getDeveLevel", remap = false)
    private int srpmixins_forward_getDeveLevel(Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call();
        else return ((SRPSaveDataMixin) (Object) target).getDeveLevel();
    }

    @WrapMethod(method = "getChoice", remap = false)
    private int srpmixins_forward_getChoice(Operation<Integer> original) {
        SRPSaveData target = this.srpmixins$getPlayerStateTarget();
        if(target == null) return original.call();
        else return ((SRPSaveDataMixin) (Object) target).getChoice();
    }

    //Chunk and combined data take everything they don't have themselves from the forward target
    @Unique
    private SRPSaveData srpmixins$getPlayerStateTarget() {
        return this.srpmixins$forwardsPlayerState() ? this.srpmixins$getForwardTarget() : null;
    }

    //Daily vector points also go to every player in the dimension or to the chunk region of each vector, calculated with their own phase
    @WrapOperation(
            method = "addUpdateNumber",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setTotalKills(IIZLnet/minecraft/world/World;ZZI)Z"),
            remap = false
    )
    private boolean srpmixins_vectorPointsToPlayers(SRPSaveData data, int dimId, int points, boolean plus, World world, boolean canChangePhase, boolean isFromSleep, int srcId, Operation<Boolean> original) {
        boolean result = original.call(data, dimId, points, plus, world, canChangePhase, isFromSleep, srcId);
        if(world == null) return result;

        if(CustomPhaseModes.playerPhases()) {
            int vectorHealth = this.getEIVHealth(dimId);
            for (EntityPlayer player : world.playerEntities) {
                if (player.isSpectator()) continue;
                SRPSaveData playerData = this.srpmixins$getByPlayer(world, player.getUniqueID());
                int playerPoints = VectorPointsLatest.getDailyPoints(vectorHealth, playerData.getEvolutionPhase(dimId));
                original.call(playerData, dimId, playerPoints, plus, world, canChangePhase, isFromSleep, srcId);
            }
        } else if(CustomPhaseModes.chunkPhases()) {
            //Each vector gives points to the chunk region it's in, regions that aren't loaded only had the dimension's data get points
            SRPWorldDataVectors vectors = (SRPWorldDataVectors) SRPWorldData.get(world);
            for (int i = 0; i < vectors.srpmixins$getVectorCount(); i++) {
                SRPSaveData region = ChunkPhasesUtil.getDataForPosition(vectors.srpmixins$getVectorPos(i), world, null);
                if (region == null) continue;
                int regionPoints = VectorPointsLatest.getDailyPoints(vectors.srpmixins$getVectorHealth(i), region.getEvolutionPhase(dimId));
                original.call(region, dimId, regionPoints, plus, world, canChangePhase, isFromSleep, srcId);
            }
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
        //With player phases the dimension's own phase doesn't matter to clients
        if(this.srpmixins$playerUUID == null && CustomPhaseModes.playerPhases()) return;
        if(this.srpmixins$playerUUID == null || world == null) {
            original.call(network, message, dimId);
            return;
        }
        EntityPlayer player = world.getPlayerEntityByUUID(this.srpmixins$playerUUID);
        if(player instanceof EntityPlayerMP) network.sendTo(message, (EntityPlayerMP) player);
    }
}
