package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.adapted.*;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityMes;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.*;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.*;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.*;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityPheon;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityVesta;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.util.VariantRulesHelper;

//@Pseudo as the last three targets only exist in SRP 1.10+, which also means the target method isn't remapped, so both names are listed
@SupportsLatestSRP
@Pseudo
@Mixin(value = {
        EntityBanoAdapted.class,
        EntityCanraAdapted.class,
        EntityEmanaAdapted.class,
        EntityHullAdapted.class,
        EntityNoglaAdapted.class,
        EntityRanracAdapted.class,
        EntityShycoAdapted.class,
        EntityBano.class,
        EntityCanra.class,
        EntityEmana.class,
        EntityHull.class,
        EntityNogla.class,
        EntityRanrac.class,
        EntityShyco.class,
        EntityLum.class,
        EntityMes.class,
        EntityButhol.class,
        EntityGothol.class,
        EntityNuuh.class,
        EntityRathol.class,
        EntityAlafha.class,
        EntityAnged.class,
        EntityEsor.class,
        EntityFlog.class,
        EntityGanro.class,
        EntityOmboo.class,
        EntityOrch.class,
        EntityPheon.class,
        EntityVesta.class
}, targets = {
        "com.dhanantry.scapeandrunparasites.entity.monster.adapted.EntityLumAdapted",
        "com.dhanantry.scapeandrunparasites.entity.monster.infected.special.EntitySpeSheep",
        "com.dhanantry.scapeandrunparasites.entity.monster.infected.special.EntitySpeVillager"
})
public abstract class VariantMixin extends EntityParasiteBase {
    public VariantMixin(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = {"onInitialSpawn", "func_180482_a"},
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;evolutionParasiteAlwaysVariant:B", remap = false),
            remap = false
    )
    private byte srpmixins_ignoreOriginalHandling(byte original){
        return VariantRulesHelper.ignoreOriginalHandling(original);
    }

    @ModifyExpressionValue(
            method = {"onInitialSpawn", "func_180482_a"},
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfig;variantChance:D", remap = false),
            remap = false
    )
    private double srpmixins_changeVariants(double original, @Cancellable CallbackInfoReturnable<IEntityLivingData> cir, @Local(name = "floo") IEntityLivingData livingData){
        return VariantRulesHelper.changeVariants(this, cir, livingData);
    }
}
