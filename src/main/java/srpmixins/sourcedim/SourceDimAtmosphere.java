package srpmixins.sourcedim;

import srpmixins.config.SRPMixinsConfigHandler;

import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import srpmixins.mixin.sourcedim.ChunkCacheAccessor;

/** Light, sound and spread settings for the source dimension. */
public class SourceDimAtmosphere {

    /** Light level of eye bushes in the source dimension (0-15). Torches are 14. 0 turns it off. */
    public static int eyeBushLight() {
        return SRPMixinsConfigHandler.tweaks.sourcedim.atmosphere.eyeBushLight;
    }

    /** Works for real worlds and for the ChunkCache the client renders chunks with. */
    public static boolean isSourceDimension(IBlockAccess access) {
        World world = null;
        if (access instanceof World) world = (World) access;
        else if (access instanceof ChunkCache) world = ((ChunkCacheAccessor) access).srpmixins$getWorld();
        return world != null && SRPWorldProvider.isSourceDimension(world);
    }
}
