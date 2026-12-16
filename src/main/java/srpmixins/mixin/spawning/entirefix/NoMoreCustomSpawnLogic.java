package srpmixins.mixin.spawning.entirefix;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_SPAWNING_ENTIRELY
)
public abstract class NoMoreCustomSpawnLogic {
    @Inject(
            method = "worldTick",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void srpmixins_dontRunCustomSpawningLogic(TickEvent.WorldTickEvent event, CallbackInfo ci){
        ci.cancel();
    }
}
