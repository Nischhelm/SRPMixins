package srpmixins.mixin.potions;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.PotionTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PotionTweaks.DIR, defaultEnabled = false,
        name = PotionTweaks.FEAR_DAMAGE_ONLY_WHEN_FLYING
)
public abstract class FearDmgConditionLatest {
    @WrapOperation(
            method = "mobFear",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;onGround:Z", remap = true),
            remap = false
    )
    private boolean srpmixins_modifyFearCondition(EntityLivingBase entity, Operation<Boolean> original){
        //Counts as on ground unless flying -> no dmg multi if jumping/falling
        if(!(entity instanceof EntityPlayer)) return true;
        EntityPlayer player = (EntityPlayer) entity;
        return !player.capabilities.isFlying && !player.isElytraFlying();
    }
}
