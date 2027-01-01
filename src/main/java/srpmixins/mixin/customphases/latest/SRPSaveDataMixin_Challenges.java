package srpmixins.mixin.customphases.latest;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData$ClockTrack;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.config.ConfigHandler;
import srpmixins.network.PhaseWarningOverhaul;
import srpmixins.util.SRPVersions;
import srpmixins.util.customphasemechanics.CustomPhaseModes;
import srpmixins.util.customphasemechanics.SRPSaveDataCombined;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;

//Difficulty and Vanilla mode are world settings, so all data takes them from the dimension's data. In Doomsday mode every player has their own clock
@SRPVersions(since = "1.10.11")
@Mixin(SRPSaveData.class)
public abstract class SRPSaveDataMixin_Challenges {
    @Shadow(remap = false) private int choice;
    @Shadow(remap = false) private boolean vanillaWorld;
    @Shadow(remap = false) private boolean doomsday;
    @Shadow(remap = false) @Final private SRPSaveData$ClockTrack phaseTrack;
    @Shadow(remap = false) @Final private SRPSaveData$ClockTrack generationTrack;
    @Shadow(remap = false) @Final private SRPSaveData$ClockTrack udTrack;

    @Shadow(remap = false) public abstract boolean isDoomsday(int dimension);
    @Shadow(remap = false) public abstract void tickDoomsday(World world);
    @Shadow(remap = false) private void resetTracks(int phase, World world) {}

    //Overworld time of the last tick of a player's clock, not saved
    @Unique private long srpmixins$lastClockTick = -1;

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

    //Combined data has the clock of its player
    @ModifyReturnValue(method = "isDoomsday", at = @At("RETURN"), remap = false)
    private boolean srpmixins_combinedDoomsday(boolean original, int dimension) {
        if (original || !((Object) this instanceof SRPSaveDataCombined)) return original;
        SRPSaveData player = ((SRPSaveDataInterface) this).srpmixins$getForwardTarget();
        return ((SRPSaveDataMixin_Challenges) (Object) player).isDoomsday(dimension);
    }

    @WrapMethod(method = "tickDoomsday", remap = false)
    private void srpmixins_tickPlayerClocks(World world, Operation<Void> original) {
        original.call(world);
        SRPSaveDataInterface self = (SRPSaveDataInterface) this;
        if (!CustomPhaseModes.playerPhases() || self.srpmixins$getForwardTarget() != null) return;
        if (world.isRemote || world.provider.getDimension() != 0 || world.getMinecraftServer() == null) return;

        boolean active = this.isDoomsday(0);
        for (EntityPlayerMP player : world.getMinecraftServer().getPlayerList().getPlayers()) {
            SRPSaveData playerData = self.srpmixins$getByPlayer(world, player.getUniqueID());
            ((SRPSaveDataMixin_Challenges) (Object) playerData).srpmixins$tickOwnClock(world, active);
        }
    }

    @Unique
    private void srpmixins$tickOwnClock(World overworld, boolean active) {
        SRPSaveData self = (SRPSaveData) (Object) this;
        if (this.doomsday != active) {
            //The clock starts at the phase the player already has
            if (active) this.resetTracks(self.getEvolutionPhase(0), overworld);
            this.doomsday = active;
            self.markDirty();
        }
        if (!active) return;

        long now = overworld.getTotalWorldTime();
        boolean wasOffline = this.srpmixins$lastClockTick == -1 || now - this.srpmixins$lastClockTick > 1;
        if (wasOffline && ConfigHandler.tweaks.phases.custom.individualTicks) {
            srpmixins$skipMissedTime(this.phaseTrack, overworld);
            srpmixins$skipMissedTime(this.generationTrack, overworld);
            srpmixins$skipMissedTime(this.udTrack, overworld);
        }
        this.srpmixins$lastClockTick = now;
        this.tickDoomsday(overworld);
    }

    @Unique
    private static void srpmixins$skipMissedTime(SRPSaveData$ClockTrack track, World overworld) {
        SRPSaveDataClockTrackAccessor accessor = (SRPSaveDataClockTrackAccessor) (Object) track;
        //-1 if the clock doesn't use the time of day
        if (accessor.srpmixins$getLastTime() >= 0) accessor.srpmixins$setLastTime(Math.max(0, overworld.getWorldTime()));
    }

    //With player phases the dimension's own clock stands still, otherwise it would announce and unlock its phases for everyone
    @WrapOperation(
            method = "tickDoomsday",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData$ClockTrack;tick(Lnet/minecraft/world/World;)Z"),
            remap = false
    )
    private boolean srpmixins_stopDimensionClock(SRPSaveData$ClockTrack track, World world, Operation<Boolean> original) {
        if (CustomPhaseModes.playerPhases() && ((SRPSaveDataInterface) this).srpmixins$getForwardTarget() == null) return false;
        return original.call(track, world);
    }

    //The vector of the Doomsday mode is dimension wide
    @WrapWithCondition(
            method = "tickDoomsday",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPWorldData;ensureClockOrigin(Lnet/minecraft/world/World;Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;)V"),
            remap = false
    )
    private boolean srpmixins_vectorOnlyFromDimension(SRPWorldData worldData, World world, SRPSaveData data) {
        return ((SRPSaveDataInterface) this).srpmixins$getForwardTarget() == null;
    }

    @WrapWithCondition(
            method = "syncClockDimensions",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;alertAllPlayerDim(Lnet/minecraft/world/World;Ljava/lang/String;I)V"),
            remap = false
    )
    private boolean srpmixins_sendClockWarningToOnePlayer(World world, String message, int warning) {
        PhaseWarningOverhaul.alertOnePlayer(world, ((SRPSaveDataInterface) this).srpmixins$getUUID(), message, warning);
        return false;
    }
}
