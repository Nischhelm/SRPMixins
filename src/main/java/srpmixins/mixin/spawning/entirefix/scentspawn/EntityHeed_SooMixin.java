package srpmixins.mixin.spawning.entirefix.scentspawn;

import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHeed;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntitySoo;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.handlers.WorldMobCapHandler;

import java.util.Collections;
import java.util.List;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(value = {EntityHeed.class, EntitySoo.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_SPAWNING_ENTIRELY
)
public abstract class EntityHeed_SooMixin extends Entity {
    public EntityHeed_SooMixin(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = "onLivingUpdate",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;loadedEntityList:Ljava/util/List;")
    )
    private List<Entity> srpmixins_dontCount(List<Entity> original){
        return Collections.emptyList();
    }

    @ModifyVariable(
            method = "onLivingUpdate",
            name = "count",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;scentCap:I", remap = false)
    )
    private int srpmixins_useOtherCounter(int original){
        return WorldMobCapHandler.scentCount.getOrDefault(this.world.provider.getDimension(), 0);
    }
}
