package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.block.IMetaName;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIBlockInfest;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.InfestationFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityAIBlockInfest.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationFixes.DIR, defaultEnabled = true,
        name = InfestationFixes.FIX_BLOCK_INFESTATION_BECKON_UPGRADE
)
public class AIBlockInfestFix {
    @ModifyExpressionValue(
            method = "updateTask",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;getBlock()Lnet/minecraft/block/Block;")
    )
    private Block srpmixins_startPropagatingStagedInfestation(Block original) {
        //Shouldn't stop when standing inside infested bush (why do we do this check?)
        return original instanceof IMetaName ? Blocks.AIR : original;
    }
}