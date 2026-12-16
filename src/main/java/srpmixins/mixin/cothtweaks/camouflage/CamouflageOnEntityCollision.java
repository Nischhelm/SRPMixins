package srpmixins.mixin.cothtweaks.camouflage;

import com.dhanantry.scapeandrunparasites.block.BlockGore;
import com.dhanantry.scapeandrunparasites.block.BlockInfestedRemain;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.handlers.CamouflageHandler;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin({BlockGore.class, BlockInfestedRemain.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.FIX_CAMOUFLAGE
)
public abstract class CamouflageOnEntityCollision{
    @ModifyExpressionValue(
            method = "onEntityCollision",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;epelChanceCOTH:D", remap = false)
    )
    private double srpmixins_fixCamouflage(double original, @Local EntityLivingBase target){
        return CamouflageHandler.getChanceFromState(original, target);
    }
}
