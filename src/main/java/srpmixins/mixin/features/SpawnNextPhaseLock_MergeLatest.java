package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.rules.ConversionPathways;
import srpmixins.util.SRPVersions;

//Lesh merging moved from ParasiteEventEntity into EntityLesh
@SRPVersions(since = "1.10.0")
@Mixin(EntityLesh.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningTweaks.DIR, defaultEnabled = false,
        name = SpawningTweaks.CONVERSION_PHASE_LOCK_RULES,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class SpawnNextPhaseLock_MergeLatest {

    @WrapOperation(
            method = "merge",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;split(Ljava/lang/String;)[Ljava/lang/String;"),
            remap = false
    )
    private String[] srpmixins_mergePhaseLock(String mergeListEntry, String sep, Operation<String[]> original, @Local(argsOnly = true) EntityParasiteBase entityIn, @Cancellable CallbackInfoReturnable<Boolean> cir){
        if(entityIn.world.isRemote || !SRPConfigSystems.useEvolution) { return original.call(mergeListEntry, sep); }
        if(EntityList.getKey(entityIn) == null) { return original.call(mergeListEntry, sep); }

        String mobIn = ConversionPathways.getNameForEntity(entityIn);
        String mobOut = mergeListEntry.substring(0, mergeListEntry.indexOf(";")).replace("srparasites:","");

        if(ConversionPathways.isPhaseLocked(entityIn, mobIn, mobOut)){
            cir.setReturnValue(false); //Don't merge
            return null;
        }

        return original.call(mergeListEntry, sep);
    }
}
