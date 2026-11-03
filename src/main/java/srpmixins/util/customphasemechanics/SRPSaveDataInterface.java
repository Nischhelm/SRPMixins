package srpmixins.util.customphasemechanics;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.capability.chunkphases.ChunkPhasesUtil;
import srpmixins.config.SRPMixinsConfigHandler;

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

    static SRPSaveData get(World world, @Nullable EntityPlayer player, @Nullable BlockPos blockPos){
        SRPSaveData data = SRPSaveData.get(world);
        if(SRPMixinsConfigHandler.playerphases.enabled) {
            if(player != null) return ((SRPSaveDataInterface) data).srpmixins$getByPlayer(world, player.getUniqueID());
            else if(blockPos != null) return ((SRPSaveDataInterface) data).srpmixins$getByBlock(world, blockPos);
            //else return data
        }
        else if(SRPMixinsConfigHandler.chunkphases.enabled) {
            //Get by player
            if(blockPos == null && player != null) blockPos = player.getPosition();
            //Neither player nor blockPos are set, should not happen
            if(blockPos == null) return data;
            return ChunkPhasesUtil.getDataForPosition(blockPos, world, data);
        }
        return data;
    }

    static SRPSaveData get(World world, @Nullable EntityPlayer player, @Nullable BlockPos blockPos, EnumSRPSaveDataMethod methodToBeCalled){
        SRPSaveData data = SRPSaveData.get(world);
        if(SRPMixinsConfigHandler.playerphases.enabled) {
            if(player != null) return ((SRPSaveDataInterface) data).srpmixins$getByPlayer(world, player.getUniqueID());
            else if(blockPos != null) return ((SRPSaveDataInterface) data).srpmixins$getByBlock(world, blockPos);
            //else return data
        }
        else if(SRPMixinsConfigHandler.chunkphases.enabled) {
            //Get by player
            if(blockPos == null && player != null) blockPos = player.getPosition();
            //Neither player nor blockPos are set, should not happen
            if(blockPos == null) return data;
            return ChunkPhasesUtil.getDataForPosition(blockPos, world, data);
        }
        return data;
    }
}