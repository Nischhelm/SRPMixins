package srpmixins.mixin.customphases.latest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import srpmixins.util.SRPVersions;

@Pseudo
@SRPVersions(since = "1.10.11")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.world.SRPSaveData$ClockTrack")
public interface SRPSaveDataClockTrackAccessor {
    @Accessor(value = "lastTime", remap = false)
    long srpmixins$getLastTime();

    @Accessor(value = "lastTime", remap = false)
    void srpmixins$setLastTime(long time);
}
