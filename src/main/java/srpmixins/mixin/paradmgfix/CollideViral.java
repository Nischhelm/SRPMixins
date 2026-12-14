package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.adapted.*;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityNuuh;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.*;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.EntityFlog;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobTweaks;

@Mixin(value = {
        EntityBanoAdapted.class,
        EntityCanraAdapted.class,
        EntityNoglaAdapted.class,
        EntityRanracAdapted.class,
        EntityShycoAdapted.class,
        EntityBano.class,
        EntityCanra.class,
        EntityNogla.class,
        EntityRanrac.class,
        EntityShyco.class,
        EntityFlog.class,
        EntityLodo.class,
        EntityMudo.class,
        EntityNuuh.class
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobTweaks.DIR, defaultEnabled = true,
        name = MobTweaks.VIRAL_STACK_SPEED_ON_TOUCH,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class CollideViral {
    @WrapWithCondition(
            method = "collideWithEntity",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/init/SRPPotions;applyStackPotion(Lnet/minecraft/potion/Potion;Lnet/minecraft/entity/EntityLivingBase;II)V", remap = false)
    )
    private boolean srpmixins_applyViralLessOften(Potion effect, EntityLivingBase entity, int duration, int amp){
        return ConfigHandler.tweaks.mobs.viralStackSpeedOnTouch == 0 || entity.ticksExisted % ConfigHandler.tweaks.mobs.viralStackSpeedOnTouch == 0;
    }
}
