package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.CothTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothTweaks.DIR, defaultEnabled = true,
        name = CothTweaks.BOSS_LOOT_IGNORES_COTH
)
public abstract class COTHBossDrops {
    @WrapMethod(method = "setLoot", remap = false)
    private void srpmixins_dropBossLoot(LivingDropsEvent event, Operation<Void> original) {
        EntityLivingBase entity = event.getEntityLiving();
        //SRP 1.10+ cancels the drops of mobs that COTH converts into parasites
        boolean cothConversion = "srparasites.coth".equals(event.getSource().getDamageType());
        if(entity != null && !(entity instanceof EntityParasiteBase) && !(entity instanceof EntityPlayer) && !entity.isNonBoss() && !cothConversion) return;
        original.call(event);
    }
}
