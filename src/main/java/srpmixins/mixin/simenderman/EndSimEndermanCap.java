package srpmixins.mixin.simenderman;

import com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobCapTweaks;
import srpmixins.handlers.WorldMobCapHandler;
import srpmixins.util.SRPVersion;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobCapTweaks.DIR, defaultEnabled = true,
        name = MobCapTweaks.END_SIMMERMEN_CONVERSION_CAP,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class EndSimEndermanCap {
    @WrapOperation(
            method = "convertEntity",
            at = @At(value="INVOKE",target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private static boolean srpmixins_simmermanCap(World world, Entity entity, Operation<Boolean> original){
        if(srpmixins$isSimmerman(entity) && world.provider.getDimension() == 1) {
            if (ConfigHandler.fixes.spawning.fixSpawningEntirely && SRPVersion.isLegacy()) { //TODO: change if fix spawning entirely is added for 1.10+
                if (WorldMobCapHandler.end_simmermanCount >= ConfigHandler.tweaks.spawning.mobCaps.endSimmermenCap * world.playerEntities.size())
                    return false;
            } else {
                int simmermancount = (int) world.loadedEntityList.stream().filter(EndSimEndermanCap::srpmixins$isSimmerman).count();
                if (simmermancount >= ConfigHandler.tweaks.spawning.mobCaps.endSimmermenCap) return false;
            }
        }
        return original.call(world, entity); //world.spawnEntity(entity)
    }

    @Unique
    private static boolean srpmixins$isSimmerman(Entity entity){
        return entity instanceof EntityInfEnderman || entity instanceof EntityInfEndermanHead || entity instanceof EntityFerEnderman;
    }
}