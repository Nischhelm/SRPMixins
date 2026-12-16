package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.util.VariantRulesHelper;
import srpmixins.util.SRPVersions;

//Rupters and simmermen have no variants to choose from in SRP 1.10+
@SRPVersions(until = "1.10.0")
@Mixin(value = {EntityMudo.class, EntityInfEnderman.class})
public abstract class VariantMixinLegacy extends EntityParasiteBase {
    public VariantMixinLegacy(World worldIn) {
        super(worldIn);
    }

    @ModifyExpressionValue(
            method = "onInitialSpawn",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfigSystems;evolutionParasiteAlwaysVariant:B", remap = false)
    )
    private byte srpmixins_ignoreOriginalHandling(byte original){
        return VariantRulesHelper.ignoreOriginalHandling(original);
    }

    @ModifyExpressionValue(
            method = "onInitialSpawn",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/config/SRPConfig;variantChance:D", remap = false)
    )
    private double srpmixins_changeVariants(double original, @Cancellable CallbackInfoReturnable<IEntityLivingData> cir, @Local(name = "floo") IEntityLivingData livingData){
        return VariantRulesHelper.changeVariants(this, cir, livingData);
    }
}
