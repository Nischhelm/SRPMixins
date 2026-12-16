package srpmixins.mixin.spawning.entirefix;

import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.handlers.SpawnPotentialsHandler;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPBiomes.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_SPAWNING_ENTIRELY
)
public class SRPBiomesMixin {
    @Inject(
            method = "clearMobSpawnList",
            at = @At("HEAD"),
            remap = false
    )
    private static void srpmixins_clearParaBiomeSpawnList(CallbackInfo ci){
        SpawnPotentialsHandler.biomeSpawns.clear();
    }
}
