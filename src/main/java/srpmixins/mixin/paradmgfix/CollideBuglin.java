package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobTweaks;
import srpmixins.util.SRPVersions;

//SRP 1.10+ throttles buglin COTH itself
@SRPVersions(until = "1.10.0")
@Mixin(EntityLodo.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobTweaks.DIR, defaultEnabled = true,
        name = MobTweaks.VIRAL_STACK_SPEED_ON_TOUCH,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class CollideBuglin {
    @WrapWithCondition(
            method = "collideWithEntity",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/init/SRPPotions;applyStackPotion(Lnet/minecraft/potion/Potion;Lnet/minecraft/entity/EntityLivingBase;II)V", remap = false)
    )
    private boolean srpmixins_applyCothLessOften(Potion effect, EntityLivingBase entity, int duration, int amp){
        return ConfigHandler.tweaks.mobs.viralStackSpeedOnTouch == 0 || entity.ticksExisted % ConfigHandler.tweaks.mobs.viralStackSpeedOnTouch == 0;
    }
}
