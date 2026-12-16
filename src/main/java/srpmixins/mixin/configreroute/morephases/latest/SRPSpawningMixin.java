package srpmixins.mixin.configreroute.morephases.latest;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.config.providers.MorePhasesConfigProvider;

import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(SRPSpawning.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPSpawningMixin {
    @Unique private static final int srpmixins$NO_PHASE = Integer.MIN_VALUE;
    @Unique private static int srpmixins$phaseList = srpmixins$NO_PHASE;

    /** Development level spawns, death raids and the phase -1 spawns stay SRP's, only the per phase lists get replaced */
    @WrapMethod(method = "getSpawns", remap = false)
    private static List<Biome.SpawnListEntry> srpmixins_getSpawns(World world, int id, int phase, SRPSaveData data, Operation<List<Biome.SpawnListEntry>> original){
        srpmixins$phaseList = srpmixins$NO_PHASE;
        List<Biome.SpawnListEntry> list = original.call(world, id, phase, data);
        int phaseList = srpmixins$phaseList;
        srpmixins$phaseList = srpmixins$NO_PHASE;
        if(phaseList < 0) return list;
        return MorePhasesConfigProvider.getSpawnList(phaseList);
    }

    /** The phase SRP picks its phase list with, after next phase dislodgements */
    @ModifyVariable(method = "getSpawns", at = @At(value = "LOAD", ordinal = 2), argsOnly = true, ordinal = 1, remap = false)
    private static int srpmixins_capturePhaseList(int phase){
        srpmixins$phaseList = phase;
        return phase;
    }

    @Inject(method = "init", at = @At("TAIL"), remap = false)
    private static void srpmixins_initSpawnLists(CallbackInfo ci){
        MorePhasesConfigProvider.initSpawnLists();
    }
}
