package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.util.SRPVersions;

//By fonnymunkey / RLMixins, unmodified
// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(WorldGenParasiteBush.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = true,
        name = ParaBiomeFixes.FIX_PARASITE_BUSH_GENERATION_LAG
)
public abstract class ParasiteBushGenerationFix {
	
	@Inject(
			method = "generate",
			at = @At("HEAD"),
			cancellable = true
	)
	public void srpmixins_dontGenerateBushIfNotLoaded(World worldIn, Random rand, BlockPos position, CallbackInfoReturnable<Boolean> cir) {
		if(!worldIn.isAreaLoaded(position, 10)) cir.setReturnValue(false);
	}
	
	@Inject(
			method = "VinGen",
			at = @At("HEAD"),
			remap = false,
			cancellable = true
	)
	public void srpmixins_dontGenerateVineIfNotLoaded(World worldIn, Random rand, BlockPos position, CallbackInfoReturnable<Boolean> cir) {
		if(!worldIn.isAreaLoaded(position, 10)) cir.setReturnValue(false);
	}
}