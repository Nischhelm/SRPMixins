package srpmixins.mixin.waterparasites;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.dhanantry.scapeandrunparasites.world.SRPWorldEntitySpawner;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobCapTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPWorldEntitySpawner.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobCapTweaks.DIR, defaultEnabled = true,
        name = MobCapTweaks.WATER_PARASITE_MOB_CAP,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class WaterParasiteCapOnSRPSpawn {

    @WrapOperation(
            method = "findChunksForSpawning",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/ForgeEventFactory;canEntitySpawn(Lnet/minecraft/entity/EntityLiving;Lnet/minecraft/world/World;FFFZ)Lnet/minecraftforge/fml/common/eventhandler/Event$Result;"),
            remap = false
    )
    private static Event.Result srpmixins_waterParasiteCap(EntityLiving entity, World world, float x, float y, float z, boolean isSpawner, Operation<Event.Result> original) {
        if(entity instanceof EntityInfSquid || entity instanceof EntityLum) {
            int waterCounter = (int) world.loadedEntityList.stream().filter(v -> v instanceof EntityInfSquid || v instanceof EntityLum).count();
            if (waterCounter > ConfigHandler.tweaks.spawning.mobCaps.waterParasiteCap) return Event.Result.DENY;
        }

        return original.call(entity, world, x, y, z, isSpawner);
    }
}