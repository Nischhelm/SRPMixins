package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.SpawningTweaks;
import srpmixins.util.SupportsLatestSRP;

import java.util.Random;

@SupportsLatestSRP
@Mixin(EntityParasiteBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningTweaks.DIR, defaultEnabled = false,
        name = SpawningTweaks.MIN_BLOCKLIGHT_THRESHOLD,
        condition = MixinConfig.Condition.NOT_EQUALS, toCompare = "7"
)
public abstract class LightLevelTwoFix extends EntityLivingBase {
    public LightLevelTwoFix(World worldIn) {
        super(worldIn);
    }

    @WrapMethod(
            method = "isValidLightLevelTwo",
            remap = false
    )
    private boolean srpmixins_earlyReturn(Operation<Boolean> original){
        //This and the next @WrapOperation is just to shuffle up this independent failure state for minimal performance gains
        if (this.getRNG().nextInt(8) != 0) return false;
        return original.call();
    }

    @WrapOperation(
            method = "isValidLightLevelTwo",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 1),
            remap = false
    )
    private int srpmixins_dontCheckLater(Random instance, int i, Operation<Integer> original){
        return 0;
    }

    @ModifyConstant(
            method = "isValidLightLevelTwo",
            constant = @Constant(intValue = 7),
            remap = false
    )
    private int srpmixins_varyBlocklightThreshold(int constant) {
        return ConfigHandler.tweaks.spawning.blockLightThresholdTwo;
    }
}