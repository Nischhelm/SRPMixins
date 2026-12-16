package srpmixins.mixin.configparsefix.spawning;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfPlayer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.configparse.ParaSpawnEntry;

import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EntityInfPlayer.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.FIX_CONFIG_LIST_PARSING
)
public abstract class EntityInfPlayerMixin {
    @Unique private static List<ParaSpawnEntry> srpmixins$spawnEntries = null;
    @Unique private static List<ParaSpawnEntry> srpmixins$spawnEntries_head = null;

    @WrapOperation(
            method = "selfExplode",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;spawnM(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;[Ljava/lang/String;IZLjava/lang/String;)V"),
            remap = false
    )
    private void srpmixins_sendSpawnEntries(EntityParasiteBase entity, String[] mobList, int particle, boolean cannotDespawn, String name, Operation<Void> original){
        if(srpmixins$spawnEntries == null) srpmixins$spawnEntries = ParaSpawnEntry.parseMobList(mobList, true);
        ParaSpawnEntry.setCurrentSpawnList(srpmixins$spawnEntries);
        original.call(entity, mobList, particle, cannotDespawn, name);
    }

    @WrapOperation(
            method = "onDeathUpdate",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;spawnM(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;[Ljava/lang/String;IZLjava/lang/String;)V"),
            remap = false
    )
    private void srpmixins_sendSpawnEntries_head(EntityParasiteBase entity, String[] mobList, int particle, boolean cannotDespawn, String name, Operation<Void> original){
        if(srpmixins$spawnEntries_head == null) srpmixins$spawnEntries_head = ParaSpawnEntry.parseMobList(mobList, true);
        ParaSpawnEntry.setCurrentSpawnList(srpmixins$spawnEntries_head);
        original.call(entity, mobList, particle, cannotDespawn, name);
    }
}
