package srpmixins.util.customphasemechanics;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import srpmixins.capability.chunkphases.ChunkPhasesUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.function.Predicate;

//Player phases and chunk phases combined.
// Phase is the higher one of player and chunk, phase -2 on either side overrides.
// Points go to the player first and to the chunk only if the player accepted them.
// Everything else (cooldown, unlocks, assimilations, can gain/lose) is player only.
public class SRPSaveDataCombined extends SRPSaveData {
    @Nullable private final SRPSaveData player;
    private final SRPSaveData global;
    private final SRPSaveData chunk;

    //Player side of the combined data while forEachSide runs the chunk side
    @Nullable private static SRPSaveData currentPlayer = null;

    private SRPSaveDataCombined(@Nullable SRPSaveData player, SRPSaveData global, SRPSaveData chunk) {
        this.player = player;
        this.global = global;
        this.chunk = chunk;
    }

    //Returns only the player data if the region isn't loaded or the dimension has no chunk phases
    public static SRPSaveData get(World world, @Nullable EntityPlayer player, @Nullable BlockPos blockPos, SRPSaveData global) {
        if (player == null && blockPos != null) player = SRPSaveDataInterface.getClosestPlayer(world, blockPos);
        if (blockPos == null && player != null) blockPos = player.getPosition();

        SRPSaveData playerData = player == null ? null : ((SRPSaveDataInterface) global).srpmixins$getByPlayer(world, player.getUniqueID());
        SRPSaveData chunkData = blockPos == null ? null : ChunkPhasesUtil.getDataForPosition(blockPos, world, null);

        if (chunkData == null) return playerData != null ? playerData : global;
        return new SRPSaveDataCombined(playerData, global, chunkData);
    }

    //Player first, chunk only if the player side returned true. Data that isn't combined just runs once.
    //Nothing changes if either side is at phase -2.
    public static boolean forEachSide(SRPSaveData data, int dimId, Predicate<SRPSaveData> addToSide) {
        if (!(data instanceof SRPSaveDataCombined)) return addToSide.test(data);
        SRPSaveDataCombined combined = (SRPSaveDataCombined) data;

        if (combined.player == null) return false;
        if (combined.getEvolutionPhase(dimId) == -2) return false;
        if (!addToSide.test(combined.player)) return false;

        SRPSaveData previousPlayer = currentPlayer;
        currentPlayer = combined.player;
        try {
            addToSide.test(combined.chunk);
        } finally {
            currentPlayer = previousPlayer;
        }
        return true;
    }

    //Data whose phase decides point amounts. Also works for the chunk side inside forEachSide.
    public static SRPSaveData playerSide(SRPSaveData data) {
        if (data instanceof SRPSaveDataCombined) return ((SRPSaveDataCombined) data).playerOrGlobal();
        return currentPlayer != null ? currentPlayer : data;
    }

    private SRPSaveData playerOrGlobal() {
        return this.player != null ? this.player : this.global;
    }

    private SRPSaveData effectiveSide(int id) {
        if (this.player == null) return this.chunk;
        byte playerPhase = this.player.getEvolutionPhase(id);
        byte chunkPhase = this.chunk.getEvolutionPhase(id);
        if (playerPhase == -2) return this.player;
        if (chunkPhase == -2) return this.chunk;
        return chunkPhase > playerPhase ? this.chunk : this.player;
    }

    //---------- Player + chunk ----------

    @Override
    public byte getEvolutionPhase(int id) {
        return effectiveSide(id).getEvolutionPhase(id);
    }

    @Override
    public int getTotalKills(int id) {
        return effectiveSide(id).getTotalKills(id);
    }

    @Override
    public boolean setTotalKills(int id, int in, boolean plus, World worldIn, boolean canChangePhase) {
        //Setting points directly is player only
        if (!plus) return this.player != null && this.player.setTotalKills(id, in, false, worldIn, canChangePhase);
        return forEachSide(this, id, side -> side.setTotalKills(id, in, true, worldIn, canChangePhase));
    }

    //---------- Player only ----------

    @Override
    public boolean setEvolutionPhase(int id, byte in, boolean override, World worldIn, boolean canChangePhase) {
        return playerOrGlobal().setEvolutionPhase(id, in, override, worldIn, canChangePhase);
    }

    @Override
    public void setCooldown(int in, World worldIn, int id) {
        playerOrGlobal().setCooldown(in, worldIn, id);
    }

    @Override
    public int getCooldown(World worldIn, int id) {
        return playerOrGlobal().getCooldown(worldIn, id);
    }

    @Override
    public boolean checkParasiteID(int in) {
        return playerOrGlobal().checkParasiteID(in);
    }

    @Override
    public ArrayList<Integer> getLockedList() {
        return playerOrGlobal().getLockedList();
    }

    @Override
    public boolean unlockParasite(int in) {
        return playerOrGlobal().unlockParasite(in);
    }

    @Override
    public void resetLock() {
        playerOrGlobal().resetLock();
    }

    @Override
    public void setGaining(boolean in, int id) {
        playerOrGlobal().setGaining(in, id);
    }

    @Override
    public boolean getCanGain(int id) {
        return playerOrGlobal().getCanGain(id);
    }

    @Override
    public void setLoss(boolean in, int id) {
        playerOrGlobal().setLoss(in, id);
    }

    @Override
    public boolean getCanLoss(int id) {
        return playerOrGlobal().getCanLoss(id);
    }

    @Override
    public int getNumberIDDataSpawn(int id) {
        return playerOrGlobal().getNumberIDDataSpawn(id);
    }

    @Override
    public void addNumberIDDataSpawn(int id) {
        playerOrGlobal().addNumberIDDataSpawn(id);
    }
}
