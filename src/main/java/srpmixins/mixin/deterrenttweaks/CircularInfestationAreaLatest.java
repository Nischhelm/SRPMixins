package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.InfestationTweaks;

import java.util.List;
import java.util.Random;
import srpmixins.util.SRPVersions;

//@Pseudo as this class doesn't exist in SRP 1.9.21
@Pseudo
@SRPVersions(since = "1.10.5")
@Mixin(targets = "com.dhanantry.scapeandrunparasites.util.convert.BeckonBlockInfestation")
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationTweaks.DIR, defaultEnabled = true,
        name = InfestationTweaks.CIRCULAR_INFESTATION_AREA
)
public abstract class CircularInfestationAreaLatest {
    @Inject(
            method = "beckonInfestation",
            at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/World;getEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;", remap = true),
            remap = false,
            cancellable = true
    )
    private static void srpmixins_returnIfDistanceHigh(World worldIn, BlockPos pos, Random rand, int stage, boolean fromVenkrol, CallbackInfo ci, @Local(name = "range") int range, @Local(name = "moblist") List<EntityParasiteBase> moblist) {
        //Same cases in which SRP only infests near a parasite, an empty list instead tries to spawn a beckon
        if(!fromVenkrol || stage >= 4 || moblist.isEmpty()) return;
        for(EntityParasiteBase mob : moblist)
            if(mob.getPosition().distanceSq(pos) <= range * range) return;
        ci.cancel();
    }
}
