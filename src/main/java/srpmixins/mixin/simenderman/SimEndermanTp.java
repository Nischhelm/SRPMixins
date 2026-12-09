package srpmixins.mixin.simenderman;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.config.ConfigHandler;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityInfEnderman.class)
public abstract class SimEndermanTp {

    @ModifyConstant(
            method = "teleportAllies",
            constant = @Constant(doubleValue = 64.0),
            remap = false
    )
    private double srpmixins_changeSimmermanTPDistance(double constant){
        return ConfigHandler.tweaks.mobs.endermen.simmermenTpDistance;
    }
}