package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.block.BlockBiomePurifier;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.BiomePurifierTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.10")
@Mixin(BlockBiomePurifier.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = BiomePurifierTweaks.DIR, defaultEnabled = true,
        name = BiomePurifierTweaks.TWEAK_BIOME_PURIFIER
)
public abstract class BiomePurifierGlowAll {
    //SRP only makes the returned Nexus parasite glow, but every one in range blocks the purifier
    @ModifyReturnValue(
            method = "findBlockingParasite",
            at = @At("RETURN"),
            remap = false
    )
    private static EntityPStationaryArchitect srpmixins_glowAllBlocking(EntityPStationaryArchitect original, World world, BlockPos pos) {
        if (original == null || !ConfigHandler.tweaks.biomePurifier.biomePurifApplyGlowingToAll) return original;
        for (EntityPStationaryArchitect nexus : world.getEntitiesWithinAABB(EntityPStationaryArchitect.class, new AxisAlignedBB(pos).grow(32), EntitySelectors.IS_ALIVE))
            nexus.addPotionEffect(new PotionEffect(MobEffects.GLOWING, ConfigHandler.tweaks.biomePurifier.biomePurifGlowingDuration, 0, false, false));
        return original;
    }
}
