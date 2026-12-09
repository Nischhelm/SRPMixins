package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.MobTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityFlam.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MobTweaks.DIR, defaultEnabled = true,
        name = MobTweaks.SUCCOR_FIXED_DAMAGE
)
public abstract class SuccorFix extends EntityMob {
    public SuccorFix(World worldIn) {
        super(worldIn);
    }

    @ModifyArg(
            method = "setDamageATT",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/attributes/IAttributeInstance;setBaseValue(D)V")
    )
    private double srpmixins_fixSuccorDamageMixin(double original) {
        return ConfigHandler.tweaks.mobs.fixedSuccorDamage * SRPConfig.globalDamageMultiplier;
    }
}