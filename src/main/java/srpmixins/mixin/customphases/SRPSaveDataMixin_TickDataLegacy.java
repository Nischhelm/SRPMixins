package srpmixins.mixin.customphases;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.SRPConfigProvider;
import srpmixins.config.folders.tweaks.CustomPhasesConfig;
import srpmixins.util.IIsTicking;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CustomPhasesConfig.DIR, defaultEnabled = true,
        name = CustomPhasesConfig.TICK_COOLDOWNS_INDIVIDUALLY
)
public abstract class SRPSaveDataMixin_TickDataLegacy {
    @Inject(method = "setCooldown", at = @At("HEAD"), remap = false)
    private void srpmixins_setCooldownTick(int newCooldownSeconds, World world, int dim, CallbackInfo ci){
        if(newCooldownSeconds < 0) newCooldownSeconds = 0;
        ((IIsTicking) this).srpmixins$setCooldownTicks(dim, newCooldownSeconds * 20);
    }

    @Inject(
            method = "setEvolutionPhase",
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;set(ILjava/lang/Object;)Ljava/lang/Object;", ordinal = 3),
            remap = false
    )
    private void srpmixins_addPhaseCooldown(int dim, byte phase, boolean doOverride, World world, boolean canChangePhase, CallbackInfoReturnable<Boolean> cir){
        IIsTicking ticking = (IIsTicking) this;
        ticking.srpmixins$setCooldownTicks(dim, ticking.srpmixins$getCooldownTicks(dim) + SRPConfigProvider.getPhaseCooldown(phase) * 20);
    }
}
