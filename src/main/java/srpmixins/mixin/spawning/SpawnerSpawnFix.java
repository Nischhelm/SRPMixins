package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

//By nischhelm / RLMixins, modified
// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPSpawning.DimensionHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_SPAWNER_BLOCK_SPAWNING
)
public abstract class SpawnerSpawnFix {

    @Inject(
            method = "onSpawn",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;loadedEntityList:Ljava/util/List;"),
            cancellable = true
    )
    private static void srpmixins_forceSpawnerSpawns(LivingSpawnEvent.CheckSpawn event, CallbackInfo ci){
        if(event.isSpawner()){
            //Skip all the mob cap etc checks if it's a spawner block
            event.setResult(Event.Result.DEFAULT);
            ci.cancel();
        }
    }
}