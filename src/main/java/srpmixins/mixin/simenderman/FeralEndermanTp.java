package srpmixins.mixin.simenderman;

import com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.config.ConfigHandler;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityFerEnderman.class)
public abstract class FeralEndermanTp {

    @ModifyConstant(
            method = "teleportAllies",
            constant = @Constant(doubleValue = 64.0),
            remap = false
    )
    private double srpmixins_changeSimmermanTPDistance(double constant){
        return ConfigHandler.tweaks.mobs.endermen.simmermenTpDistance;
    }
}