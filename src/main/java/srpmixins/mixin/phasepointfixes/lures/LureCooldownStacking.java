package srpmixins.mixin.phasepointfixes.lures;

import com.dhanantry.scapeandrunparasites.block.BlockEvolutionLure;
import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.LureTweaks;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(BlockEvolutionLure.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = LureTweaks.DIR, defaultEnabled = true,
        name = LureTweaks.LURES_STACK_COOLDOWN
)
public abstract class LureCooldownStacking {

    @ModifyArg(
            method = "onBlockActivated",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;setCooldown(ILnet/minecraft/world/World;I)V", remap = false),
            index = 0
    )
    private int srpmixins_lureCooldownStacking(int original, @Local(argsOnly = true) World world, @Local SRPSaveData data) {
        return original + data.getCooldown(world, world.provider.getDimension());
    }
}