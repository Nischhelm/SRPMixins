package srpmixins.mixin.customphases.latest;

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

@SRPVersions(since = "1.10.0")
@Mixin(SRPSaveData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CustomPhasesConfig.DIR, defaultEnabled = true,
        name = CustomPhasesConfig.TICK_COOLDOWNS_INDIVIDUALLY
)
public abstract class SRPSaveDataMixin_TickData {
    //SRP 1.10+ lures that fail add the remaining cooldown (adding = true)
    @Inject(method = "setCooldown", at = @At("HEAD"), remap = false)
    private void srpmixins_setCooldownTick(int newCooldownSeconds, World world, int dim, boolean adding, CallbackInfo ci){
        if(newCooldownSeconds < 0) newCooldownSeconds = 0;
        IIsTicking ticking = (IIsTicking) this;
        ticking.srpmixins$setCooldownTicks(dim, newCooldownSeconds * 20 + (adding ? ticking.srpmixins$getCooldownTicks(dim) : 0));
    }

    @Inject(
            method = "setEvolutionPhase",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/world/SRPSaveData;checkForUnlock(BILnet/minecraft/world/World;)V"),
            remap = false
    )
    private void srpmixins_addPhaseCooldown(int dim, byte phase, boolean doOverride, World world, CallbackInfoReturnable<Boolean> cir){
        if(world == null) return;
        IIsTicking ticking = (IIsTicking) this;
        ticking.srpmixins$setCooldownTicks(dim, ticking.srpmixins$getCooldownTicks(dim) + SRPConfigProvider.getPhaseCooldown(phase) * 20);
    }
}
