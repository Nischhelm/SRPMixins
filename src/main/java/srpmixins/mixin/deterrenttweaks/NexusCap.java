package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobCapTweaks;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as SRPWorldParasiteSpawner only exists in SRP 1.10+, which spawns through it instead of SRPWorldEntitySpawner
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.world.SRPWorldEntitySpawner",
        "com.dhanantry.scapeandrunparasites.world.SRPWorldParasiteSpawner"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobCapTweaks.DIR, defaultEnabled = true,
        name = MobCapTweaks.NEXUS_MOB_CAP,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class NexusCap {

    @WrapOperation(
            method = {"findChunksForSpawning", "findChunksForSpawningVanilla", "findChunksForSpawningOrigin"},
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/ForgeEventFactory;canEntitySpawn(Lnet/minecraft/entity/EntityLiving;Lnet/minecraft/world/World;FFFZ)Lnet/minecraftforge/fml/common/eventhandler/Event$Result;"),
            remap = false
    )
    private static Event.Result srpmixins_nexusCap(EntityLiving entity, World world, float x, float y, float z, boolean isSpawner, Operation<Event.Result> original) {
        if(entity instanceof EntityPStationaryArchitect) {
            int nexusCounter = (int) world.loadedEntityList.stream().filter(v -> v instanceof EntityPStationaryArchitect).count();
            if (nexusCounter > ConfigHandler.tweaks.spawning.mobCaps.nexusCap) return Event.Result.DENY;
        }

        return original.call(entity, world, x, y, z, isSpawner);
    }
}