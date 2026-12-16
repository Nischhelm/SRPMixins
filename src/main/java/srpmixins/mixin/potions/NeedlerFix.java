
package srpmixins.mixin.potions;

import com.dhanantry.scapeandrunparasites.potion.SRPEffectBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.PotionFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPEffectBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = PotionFixes.DIR, defaultEnabled = true,
        name = PotionFixes.NEEDLER_FIX
)
public abstract class NeedlerFix {
    @Redirect(
            method = "effectNeedler",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F"),
            remap = false
    )
    private float srpmixins_applyLimitCorrectly(float damage, float maxDamage){
        //Fix SRP using max(a,b) instead of correctly using min(a,b)
        return Math.min(damage,maxDamage);
    }

    @ModifyReceiver(
            method = "effectNeedler",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ResourceLocation;toString()Ljava/lang/String;")
    )
    private ResourceLocation srpmixins_stopCrashIfPlayer(ResourceLocation instance, @Local(argsOnly = true) EntityLivingBase entity){
        //Player entities are not in the forge entity list, so they need special handling
        if(entity instanceof EntityPlayer) return new ResourceLocation("srpmixins:disabled_auto_exception");
        return instance;
    }

    @WrapOperation(
            method = "effectNeedler",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;checkName(Ljava/lang/String;[Ljava/lang/String;Z)Z"),
            remap = false
    )
    private boolean srpmixins_dontCheckForPlayer(String mobId, String[] blackList, boolean isWhitelist, Operation<Boolean> original, @Local(argsOnly = true) EntityLivingBase entity){
        //If it's a player, use the custom config instead of SRP blacklist
        if(entity instanceof EntityPlayer) return !ConfigHandler.fixes.potions.allowPlayerNeedler;
        return original.call(mobId, blackList, isWhitelist);
    }

    @ModifyExpressionValue(
            method = "effectNeedler",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;needlerDamage:F"),
            remap = false
    )
    private float srpmixins_varyMultiplierForPlayer(float original, @Local(argsOnly = true) EntityLivingBase entity){
        //If it's a player, use the custom config instead of SRP health percentage (for first aid for example)
        //Negative values use the SRP health percentage
        if(entity instanceof EntityPlayer && ConfigHandler.fixes.potions.playerNeedlerMulti >= 0) return ConfigHandler.fixes.potions.playerNeedlerMulti;
        return original;
    }
}