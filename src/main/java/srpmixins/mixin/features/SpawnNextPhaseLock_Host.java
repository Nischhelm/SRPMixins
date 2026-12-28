package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfVillager;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.rules.ConversionPathways;

//While locked, killed skeletons count as normal kills
@Mixin({EntityInfHuman.class, EntityInfVillager.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningTweaks.DIR, defaultEnabled = false,
        name = SpawningTweaks.CONVERSION_PHASE_LOCK_RULES,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class SpawnNextPhaseLock_Host {

    @ModifyExpressionValue(
            method = "onKillEntity",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigMobs;hostEnabled:Z", remap = false)
    )
    private boolean srpmixins_hostPhaseLock(boolean hostEnabled, @Local(argsOnly = true) EntityLivingBase victim){
        if(!hostEnabled || !(victim instanceof AbstractSkeleton)) return hostEnabled;
        return !ConversionPathways.isPhaseLocked((Entity) (Object) this, "host");
    }
}
