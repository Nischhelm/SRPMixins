package srpmixins.mixin.sourcedim;

import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.ArrayList;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.util.SupportsLatestSRP;

/** SRP keeps nodes and colonies as parallel lists of coordinates. The root organs need to read and move them. */
@SupportsLatestSRP
@Mixin(SRPWorldData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public interface SRPWorldDataAccessor {
    @Accessor(value = "nodeX", remap = false) ArrayList<Integer> srpmixins$getNodeX();
    @Accessor(value = "nodeY", remap = false) ArrayList<Integer> srpmixins$getNodeY();
    @Accessor(value = "nodeZ", remap = false) ArrayList<Integer> srpmixins$getNodeZ();
    @Accessor(value = "colonyX", remap = false) ArrayList<Integer> srpmixins$getColonyX();
    @Accessor(value = "colonyY", remap = false) ArrayList<Integer> srpmixins$getColonyY();
    @Accessor(value = "colonyZ", remap = false) ArrayList<Integer> srpmixins$getColonyZ();
}
