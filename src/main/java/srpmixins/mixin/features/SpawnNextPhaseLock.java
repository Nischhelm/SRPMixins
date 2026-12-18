package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.rules.ConversionPathways;

@Mixin(value = ParasiteEventEntity.class, priority = 1001)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningTweaks.DIR, defaultEnabled = false,
        name = SpawningTweaks.CONVERSION_PHASE_LOCK_RULES,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public abstract class SpawnNextPhaseLock {

    @WrapMethod(
            method = "spawnNext",
            remap = false
    )
    private static void srpmixins_spawnNextPhaseLock(EntityParasiteBase entityIn, EntityParasiteBase entityOut, boolean effects, boolean thunder, Operation<Void> original){
        if(entityIn.world.isRemote || !SRPConfigSystems.useEvolution) { original.call(entityIn, entityOut, effects, thunder); return; }

        String mobIn = ConversionPathways.getNameForEntity(entityIn);
        String mobOut = ConversionPathways.getNameForEntity(entityOut);
        if(mobIn.isEmpty() || mobOut.isEmpty()) { original.call(entityIn, entityOut, effects, thunder); return; }

        if(!ConversionPathways.isPhaseLocked(entityIn, mobIn, mobOut))
            original.call(entityIn, entityOut, effects, thunder);
        //else no conversion
    }

    @WrapOperation(
            method = "convertEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityList;createEntityByIDFromName(Lnet/minecraft/util/ResourceLocation;Lnet/minecraft/world/World;)Lnet/minecraft/entity/Entity;")
    )
    private static Entity srpmixins_conversionPhaseLock(ResourceLocation locOut, World worldIn, Operation<Entity> original, @Local(argsOnly = true) EntityLivingBase entityIn, @Local(ordinal = 0) String mobIn, @Cancellable CallbackInfo ci){
        if(entityIn.world.isRemote || !SRPConfigSystems.useEvolution) { return original.call(locOut, worldIn); }
        if(locOut == null) return null;

        mobIn = mobIn.replace("srparasites:","");
        String mobOut = locOut.toString().replace("srparasites:","");

        if(ConversionPathways.isPhaseLocked(entityIn, mobIn, mobOut)){
            ci.cancel(); //Don't convert
            return null;
        }

        return original.call(locOut, worldIn);
    }

    @WrapOperation(
            method = {"convertEntityFeral", "hijackEntity"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityList;createEntityByIDFromName(Lnet/minecraft/util/ResourceLocation;Lnet/minecraft/world/World;)Lnet/minecraft/entity/Entity;")
    )
    private static Entity srpmixins_conversionPhaseLockFeralAndHijack(ResourceLocation locOut, World worldIn, Operation<Entity> original, @Local(argsOnly = true) EntityLivingBase entityIn, @Local(ordinal = 0) String mobIn, @Cancellable CallbackInfoReturnable<Boolean> cir){
        if(entityIn.world.isRemote || !SRPConfigSystems.useEvolution) { return original.call(locOut, worldIn); }
        if(locOut == null) return null;

        mobIn = mobIn.replace("srparasites:","");
        String mobOut = locOut.toString().replace("srparasites:","");

        if(ConversionPathways.isPhaseLocked(entityIn, mobIn, mobOut)){
            cir.setReturnValue(false); //Don't convert
            return null;
        }

        return original.call(locOut, worldIn);
    }

    @Inject(
            method = "spawnInsider",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/monster/crude/EntityInhooS;<init>(Lnet/minecraft/world/World;)V"),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_incompleteFormPhaseLock(EntityLivingBase entity, World world, NBTTagCompound tags, CallbackInfo ci){
        if(entity.world.isRemote || !SRPConfigSystems.useEvolution) return;

        ResourceLocation locIn = EntityList.getKey(entity);
        if(locIn == null) return;

        String mobIn = ConversionPathways.getNameForEntity(entity);
        String mobOut = "incompleteform";

        if(ConversionPathways.isPhaseLocked(entity, mobIn, mobOut)) ci.cancel(); //Don't convert
    }
}
