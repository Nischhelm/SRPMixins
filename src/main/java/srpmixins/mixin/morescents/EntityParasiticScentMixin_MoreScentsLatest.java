package srpmixins.mixin.morescents;

import com.dhanantry.scapeandrunparasites.entity.EntityParasiticScent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MoreScentsConfig;
import srpmixins.config.providers.MoreScentsConfigProvider;
import srpmixins.util.SRPVersions;

@SRPVersions(since = "1.10.10")
@Mixin(EntityParasiticScent.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MoreScentsConfig.DIR, defaultEnabled = false,
        name = MoreScentsConfig.ENABLE_MORE_SCENTS
)
public abstract class EntityParasiticScentMixin_MoreScentsLatest {
    @Shadow(remap = false) private byte getareaValue() { return 0; }

    //SRP 1.10+ picks the wave spawn list here instead of in EntityRof
    @WrapMethod(method = "getMob", remap = false)
    private String[] srpmixins_modifyScentSpawnListsViaMoreScents(Operation<String[]> original) {
        return MoreScentsConfigProvider.getWaveSpawnArray(this.getareaValue());
    }

    //Points a scent deployed by a carcass starts with
    @WrapMethod(method = "getScentLevelPoints", remap = false)
    private static int srpmixins_scentLevelPointsViaMoreScents(int level, Operation<Integer> original) {
        return ConfigHandler.tweaks.scents.get(Math.min(level, ConfigHandler.tweaks.scents.maxScentLevel)).pointsRequired;
    }
}
