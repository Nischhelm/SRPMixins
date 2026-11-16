package srpmixins.mixin.sourcedim;

import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The client renders chunks through a ChunkCache, which hides its world. Needed to tell which dimension a block is in. */
@Mixin(ChunkCache.class)
public interface ChunkCacheAccessor {
    @Accessor("world")
    World srpmixins$getWorld();
}
