package srpmixins.mixin.simenderman;

import com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningTweaks.DIR, defaultEnabled = true,
        name = SpawningTweaks.END_SIMMERMEN_DESPAWN
)
public abstract class EndSimEndermanDespawn {

    @ModifyArg(
            method = {"convertEntity", "convertEntityFeral"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityPInfected;cannotDespawn(Z)V"),
            remap = false
    )
    private static boolean srpmixins_endSimmermenDespawn(boolean originalCanDespawn, @Local(name = "outOne") Entity parasite){
        return srpmixins$endSimmermenDespawn(originalCanDespawn, parasite);
    }

    @ModifyArg(
            method = "convertEntityFeral",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityPFeral;cannotDespawn(Z)V"),
            remap = false
    )
    private static boolean srpmixins_endFeralEndermenDespawn(boolean originalCanDespawn, @Local(name = "outOne") Entity parasite){
        return srpmixins$endSimmermenDespawn(originalCanDespawn, parasite);
    }

    @Unique
    private static boolean srpmixins$endSimmermenDespawn(boolean originalCanDespawn, Entity parasite){
        if(parasite instanceof EntityInfEnderman || parasite instanceof EntityInfEndermanHead || parasite instanceof EntityFerEnderman)
            if(parasite.world.provider.getDimension()==1)
                return true;
        return originalCanDespawn;
    }
}