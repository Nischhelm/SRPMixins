package srpmixins.util.customphasemechanics;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.capability.chunkphases.ChunkPhasesUtil;
import srpmixins.util.SRPSaveDataLatest;
import srpmixins.util.SRPVersion;

import javax.annotation.Nullable;
import java.util.UUID;

public interface SRPSaveDataInterface {

    void srpmixins$setUUID(UUID uuid);
    UUID srpmixins$getUUID();
    boolean srpmixins$getIsLegacy();
    void srpmixins$setIsLegacy();

    //For player phases
    SRPSaveData srpmixins$getByPlayer(World world, UUID playerUUID);
    SRPSaveData srpmixins$getByBlock(World world, BlockPos blockPos);

    void srpmixins$checkForUnlock(byte phase, int dimId, World world);

    //SRP 1.10+ only: data that player, chunk and combined data hand dimension wide things like dislodgements and vectors to. Null for the dimension's own data
    @Nullable
    SRPSaveData srpmixins$getForwardTarget();
    //SRP 1.10+ only: true if unlocks, can gain/lose, assimilations, generations and the ubiq development level also come from the forward target
    boolean srpmixins$forwardsPlayerState();

    //The dimension's own data, without player or chunk phases
    static SRPSaveData getGlobal(World world){
        return SRPVersion.isLegacy() ? SRPSaveData.get(world) : SRPSaveDataLatest.get(world);
    }

    static SRPSaveData get(World world, @Nullable EntityPlayer player, @Nullable BlockPos blockPos){
        return get(world, player, blockPos, EnumSRPSaveDataMethod.MULTIPLE_BOTH);
    }

    static SRPSaveData get(World world, @Nullable EntityPlayer player, @Nullable BlockPos blockPos, EnumSRPSaveDataMethod methodToBeCalled){
        SRPSaveData data = getGlobal(world);
        boolean usePlayer = CustomPhaseModes.playerPhases();
        boolean useChunk = CustomPhaseModes.chunkPhases();

        if(usePlayer && useChunk) {
            if(methodToBeCalled.handledBy == EnumSRPSaveDataMethod.HandledBy.BOTH)
                return SRPSaveDataCombined.get(world, player, blockPos, data);
            usePlayer = methodToBeCalled.handledBy == EnumSRPSaveDataMethod.HandledBy.PLAYER;
            useChunk = !usePlayer;
        }

        if(usePlayer) {
            if(player != null) return ((SRPSaveDataInterface) data).srpmixins$getByPlayer(world, player.getUniqueID());
            else if(blockPos != null) return ((SRPSaveDataInterface) data).srpmixins$getByBlock(world, blockPos);
            //else return data
        }
        else if(useChunk) {
            //Get by player
            if(blockPos == null && player != null) blockPos = player.getPosition();
            //Neither player nor blockPos are set, should not happen
            if(blockPos == null) return data;
            return ChunkPhasesUtil.getDataForPosition(blockPos, world, data);
        }
        return data;
    }

    //Closest non-spectator player
    @Nullable
    static EntityPlayer getClosestPlayer(World world, BlockPos blockPos) {
        double maxDist = 256;
        double x = blockPos.getX();
        double y = blockPos.getY();
        double z = blockPos.getZ();

        double minDist = -1.0D;
        EntityPlayer closestPlayer = null;

        for (EntityPlayer player: world.playerEntities){
            if (!player.isSpectator()){
                double currDistXZ = Math.max(Math.abs(player.posX-x), Math.abs(player.posZ-z));
                double currDist = player.getDistanceSq(x,y,z);

                if (currDistXZ < maxDist*maxDist && (minDist == -1.0D || currDist < minDist)){
                    minDist = currDist;
                    closestPlayer = player;
                }
            }
        }

        return closestPlayer;
    }
}
