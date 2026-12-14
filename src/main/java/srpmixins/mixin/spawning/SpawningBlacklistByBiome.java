package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.world.SRPWorldEntitySpawner;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.handlers.SpawnPotentialsHandler;

//No toggle, an empty whitelist doesn't really make sense here
@Mixin(SRPWorldEntitySpawner.class)
public abstract class SpawningBlacklistByBiome {

    @WrapMethod(method = "getSpawnListEntryForTypeAt", remap = false)
    private static Biome.SpawnListEntry srpmixins_blacklistBiomesAndDimensions(WorldServer worldServerIn, BlockPos pos, Operation<Biome.SpawnListEntry> original){
        if(SpawnPotentialsHandler.isSpawnBlacklisted(worldServerIn, pos, worldServerIn.getBiome(pos))) return null;
        return original.call(worldServerIn, pos);
    }
}
