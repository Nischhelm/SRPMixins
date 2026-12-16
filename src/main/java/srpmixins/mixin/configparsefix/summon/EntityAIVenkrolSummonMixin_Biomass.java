package srpmixins.mixin.configparsefix.summon;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.configparse.ParaSpawnEntry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EntityAIVenkrolSummon.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.FIX_CONFIG_LIST_PARSING
)
public abstract class EntityAIVenkrolSummonMixin_Biomass {
    @Unique private static final Map<Integer, List<ParaSpawnEntry>> srpmixins$spawnEntryMap = new HashMap<>();

    @WrapOperation(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;spawnBiomassFromBeckon(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;ILnet/minecraft/entity/EntityLivingBase;Z[Ljava/lang/String;[Ljava/lang/String;)Z"),
            remap = false
    )
    private boolean srpmixins_sendSummonEntries(EntityParasiteBase entityin, int stage, EntityLivingBase target, boolean countSummons, String[] ground, String[] air, Operation<Boolean> original){
        boolean isGround =  target.posY - entityin.posY < 3.0;
        int identifier = stage * 2 + (isGround ? 0 : 1); //to map spawn entry lists to stage x ground/air
        if(!srpmixins$spawnEntryMap.containsKey(identifier))
            srpmixins$spawnEntryMap.put(identifier, ParaSpawnEntry.parseMobList(isGround ? ground : air, false));

        ParaSpawnEntry.setCurrentSpawnList(srpmixins$spawnEntryMap.get(identifier));
        return original.call(entityin, stage, target, countSummons, ground, air);
    }
}
