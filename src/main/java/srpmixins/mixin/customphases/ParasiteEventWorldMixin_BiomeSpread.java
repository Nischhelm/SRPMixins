package srpmixins.mixin.customphases;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventWorld.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = false,
        name = ParaBiomeFixes.BIOME_SPREAD_PERFORMANCE_OVERHAUL,
        condition = MixinConfig.Condition.FALSE
)
public abstract class ParasiteEventWorldMixin_BiomeSpread {
    @Redirect(
            method={"spreadBiomeBlockStain","spreadBiomeBlockTrunk"},
            at=@At(value="INVOKE",target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;get(Lnet/minecraft/world/World;)Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;"),
            remap=false
    )
    private static SRPSaveData srpmixins_getPlayerData(World world, @Local(argsOnly = true) BlockPos blockPos){
        return SRPSaveDataInterface.get(world,null,blockPos, EnumSRPSaveDataMethod.ADD_POINTS);
    }
}