package srpmixins.mixin.waterparasites;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.compat.CompatUtil;
import srpmixins.compat.SRPExtraCompat;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobCapTweaks;
import srpmixins.handlers.WorldMobCapHandler;
import srpmixins.util.SRPVersion;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobCapTweaks.DIR, defaultEnabled = true,
        name = MobCapTweaks.WATER_PARASITE_MOB_CAP,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class WaterParasiteCapOnConversion {
    @WrapWithCondition(
            method = "convertEntity",
            at = @At(value="INVOKE",target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private static boolean srpmixins_infSquidCap(World world, Entity entity){
        if(srpmixins$isWaterPara(entity)) {
            if(ConfigHandler.fixes.spawning.fixSpawningEntirely && SRPVersion.isLegacy()) //TODO: change if fix spawning entirely is added for 1.10+
                return WorldMobCapHandler.waterCount.get(world.provider.getDimension()) < ConfigHandler.tweaks.spawning.mobCaps.waterParasiteCap * 1.5;
            else {
                int infSquidCount = (int) world.loadedEntityList.stream().filter(e -> e instanceof EntityInfSquid).count();
                return infSquidCount < ConfigHandler.tweaks.spawning.mobCaps.waterParasiteCap;
            }
        }
        return true;
    }

    @Unique
    private static boolean srpmixins$isWaterPara(Entity entity){
        if(entity instanceof EntityInfSquid) return true;
        if(CompatUtil.srpextra.isLoaded() && SRPExtraCompat.isWaterParasite(entity)) return true;
        return false;
    }
}