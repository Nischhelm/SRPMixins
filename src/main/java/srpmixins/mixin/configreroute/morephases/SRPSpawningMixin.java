package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.config.providers.MorePhasesConfigProvider;

import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPSpawning.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPSpawningMixin {
    @WrapMethod(method = "getSpawns", remap = false)
    private static List<Biome.SpawnListEntry> srpmixins_getSpawns(byte phase, Operation<List<Biome.SpawnListEntry>> original){
        return MorePhasesConfigProvider.getSpawnList(phase);
    }

    @Inject(
            method = "init",
            at = @At(value = "NEW", target = "()Ljava/util/ArrayList;", ordinal = 0),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_initSpawnLists(CallbackInfo ci){
        MorePhasesConfigProvider.initSpawnLists();
        ci.cancel();
    }
}
