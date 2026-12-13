package srpmixins.mixin.sourcedim;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SourceDimConfig;
import srpmixins.util.SupportsLatestSRP;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The client renders chunks through a ChunkCache, which hides its world. Needed to tell which dimension a block is in. */
@SupportsLatestSRP
@Mixin(ChunkCache.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SourceDimConfig.DIR, defaultEnabled = false,
        name = SourceDimConfig.ENABLE_SOURCE_DIMENSION
)
public interface ChunkCacheAccessor {
    @Accessor("world")
    World srpmixins$getWorld();
}
