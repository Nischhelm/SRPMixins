package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;

@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = false,
        name = ParaBiomeFixes.BIOME_SPREAD_PERFORMANCE_OVERHAUL,
        condition = MixinConfig.Condition.FALSE
)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = false,
        name = ParaBiomeFixes.FIX_PARASITIC_BIOME_SPREADING_LIMIT
)
public class BiomeSpreadLimitFix {
    @Shadow(remap = false) public static int blockParasiteCount;

    @Inject(
            method = "spreadBiomeBlockStain",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_stopIfOverLimit(World worldIn, BlockPos pos, Random rand, CallbackInfo ci){
        if(blockParasiteCount > SRPConfig.BlockParasiteLimit) ci.cancel();
    }
}
