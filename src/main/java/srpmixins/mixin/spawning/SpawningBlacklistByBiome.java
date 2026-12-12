package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import srpmixins.handlers.SpawnPotentialsHandler;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as SRPWorldParasiteSpawner only exists in SRP 1.10+, which spawns through it instead of SRPWorldEntitySpawner
@SupportsLatestSRP
@Pseudo
//No toggle, an empty whitelist doesn't really make sense here
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.world.SRPWorldEntitySpawner",
        "com.dhanantry.scapeandrunparasites.world.SRPWorldParasiteSpawner"
})
public abstract class SpawningBlacklistByBiome {
    @WrapMethod(method = "getSpawnListEntryForTypeAt", remap = false)
    private static Biome.SpawnListEntry srpmixins_blacklistBiomesAndDimensions(WorldServer worldServerIn, BlockPos pos, Operation<Biome.SpawnListEntry> original){
        if(SpawnPotentialsHandler.isSpawnBlacklisted(worldServerIn, pos, worldServerIn.getBiome(pos))) return null;
        return original.call(worldServerIn, pos);
    }

    //SRP 1.10+ origin spawning calls this directly
    @WrapMethod(method = "getSpawnListEntryForTypeAtOrigin", remap = false)
    private static Biome.SpawnListEntry srpmixins_blacklistBiomesAndDimensionsOrigin(WorldServer worldServerIn, BlockPos pos, SRPSaveData saveData, SRPWorldData worldData, boolean originsExist, boolean originlessAllowed, Operation<Biome.SpawnListEntry> original){
        if(SpawnPotentialsHandler.isSpawnBlacklisted(worldServerIn, pos, worldServerIn.getBiome(pos))) return null;
        return original.call(worldServerIn, pos, saveData, worldData, originsExist, originlessAllowed);
    }
}
