package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;

import java.util.Random;
import srpmixins.util.SRPVersions;

//@Pseudo as this class doesn't exist in SRP 1.9.21
@Pseudo
@SRPVersions(since = "1.10.0")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.block.BlockParasiteSpreading")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = false,
        name = ParaBiomeFixes.FIX_PARASITIC_BIOME_SPREADING_LIMIT
)
public abstract class BiomeSpreadLimitFixLatest {
    @Shadow(remap = false) public static int blockParasiteCount;

    @WrapMethod(method = "spreadBiomeBlockStain", remap = false)
    private static void srpmixins_stopIfOverLimit(World worldIn, BlockPos pos, Random rand, Operation<Void> original){
        if(blockParasiteCount > SRPConfig.BlockParasiteLimit) return;
        original.call(worldIn, pos, rand);
    }
}
