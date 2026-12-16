package srpmixins.mixin.spawning.entirefix;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.handlers.WorldMobCapHandler;

import java.util.Collections;
import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityIki$AIBomb")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_SPAWNING_ENTIRELY
)
public abstract class PrimVerminSummonFix {
    @Shadow(remap = false) @Final private EntityParasiteBase parent;

    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;loadedEntityList:Ljava/util/List;")
    )
    private List<Entity> srpmixins_dontCountBruh(List<Entity> original){
        return Collections.emptyList();
    }

    @ModifyVariable(
            method = "updateTask",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfig;worldGnatCap:I", remap = false),
            name = "count"
    )
    private int srpmixins_useGlobalCount(int value){
        return WorldMobCapHandler.gnatCount.getOrDefault(this.parent.world.provider.getDimension(), 0);
    }
}
