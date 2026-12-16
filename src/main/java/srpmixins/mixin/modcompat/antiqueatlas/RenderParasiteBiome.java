package srpmixins.mixin.modcompat.antiqueatlas;

import com.dhanantry.scapeandrunparasites.init.SRPBiomes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import hunternif.mc.atlas.core.BiomeDetectorBase;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.compat.AntiqueAtlasCompat;
import srpmixins.config.folders.modcompat.AntiqueAtlasCompatConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(BiomeDetectorBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = AntiqueAtlasCompatConfig.DIR, defaultEnabled = true,
        name = AntiqueAtlasCompatConfig.RENDER_BIOME_TILE
)
@MixinConfig.CompatHandling(
        modid = "antiqueatlas",
        desired = true,
        reason = "Mod Compat for Antique Atlas, requires Antique Atlas",
        warnIngame = false
)
public abstract class RenderParasiteBiome {
    @ModifyExpressionValue(
            method = "getBiomeID",
            at = @At(value = "FIELD", target = "Lhunternif/mc/atlas/core/BiomeDetectorBase;waterPoolBiomeID:I"),
            remap = false
    )
    private int aaam_replacePondsIfParasiteBiome(int original, @Local(name = "biomeID") int biomeId){
        if(biomeId == Biome.getIdForBiome(SRPBiomes.biomeInfested))
            return AntiqueAtlasCompat.bloodyRiverPseudoBiomeId;
        return original;
    }

    @ModifyExpressionValue(
            method = "getBiomeID",
            at = @At(value = "FIELD", target = "Lhunternif/mc/atlas/core/BiomeDetectorBase;doScanRavines:Z"),
            remap = false
    )
    private boolean aaam_skipRavinesIfParasiteBiome(boolean original, @Local(name = "biomeID") int biomeId){
        return original && biomeId != Biome.getIdForBiome(SRPBiomes.biomeInfested); //don't render ravines in para biome (looks bad)
    }
}
