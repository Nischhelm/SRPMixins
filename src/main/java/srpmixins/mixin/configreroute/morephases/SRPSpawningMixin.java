package srpmixins.mixin.configreroute.morephases;

import com.dhanantry.scapeandrunparasites.init.SRPSpawning;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MorePhasesConfig;
import srpmixins.config.providers.MorePhasesConfigProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(SRPSpawning.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MorePhasesConfig.DIR, defaultEnabled = false,
        name = MorePhasesConfig.ENABLE_MORE_PHASES
)
public abstract class SRPSpawningMixin {
    @Unique private static final Map<Byte, List<Biome.SpawnListEntry>> srpmixins$spawnLists = new HashMap<>();

    @WrapMethod(method = "getSpawns", remap = false)
    private static List<Biome.SpawnListEntry> srpmixins_getSpawns(byte phase, Operation<List<Biome.SpawnListEntry>> original){
        return srpmixins$spawnLists.get(phase);
    }

    @Inject(
            method = "init",
            at = @At(value = "NEW", target = "()Ljava/util/ArrayList;", ordinal = 0),
            remap = false,
            cancellable = true
    )
    @SuppressWarnings("unchecked")
    private static void srpmixins_initSpawnLists(CallbackInfo ci){
        for(MorePhasesConfig.PhaseSpawnEntry spawnEntry : ConfigHandler.tweaks.phases.morePhases.phaseSpawnList) {
            ResourceLocation mobId = new ResourceLocation(spawnEntry.mob.trim());
            Class<? extends Entity> mobClass = EntityList.getClass(mobId);
            if(mobClass == null || !EntityLiving.class.isAssignableFrom(mobClass)){
                Tags.LOGGER.warn("SRPMixins unable to parse \"More Phases\" Spawn List entry, mob doesn't exist or is not EntityLiving: {}", mobId.toString());
                continue;
            }

            Biome.SpawnListEntry entry = new Biome.SpawnListEntry((Class<? extends EntityLiving>) mobClass, spawnEntry.weight, spawnEntry.minGroup, spawnEntry.maxGroup);
            for (byte i : MorePhasesConfigProvider.parsePhaseList(spawnEntry.phases)) {
                srpmixins$spawnLists.computeIfAbsent(i, k -> new ArrayList<>());
                srpmixins$spawnLists.get(i).add(entry);
            }
        }
        ci.cancel();
    }
}
