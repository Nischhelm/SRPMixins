package srpmixins.mixin.vanilla;

import fermiumbooter.annotations.MixinConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.AdaptationTweaks;
import srpmixins.util.SupportsLatestSRP;
import srpmixins.util.adaptation.Adaptation;
import srpmixins.util.adaptation.AdaptationHandler;
import srpmixins.util.adaptation.IAdaptationHolder;

@SupportsLatestSRP
@Mixin(ItemStack.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = AdaptationTweaks.DIR, defaultEnabled = true,
        name = AdaptationTweaks.OVERHAUL_ADAPTATION
)
public abstract class AdaptationItemStackMixin implements IAdaptationHolder {
    @Unique private Adaptation srpmixins$adaptation = null;

    @Override
    public Adaptation srpmixins$getAdaptation() {
        return this.srpmixins$adaptation;
    }

    @Override
    public void srpmixins$setAdaptation(Adaptation adaptation) {
        this.srpmixins$adaptation = adaptation;
    }

    @Inject(
            method = "<init>(Lnet/minecraft/nbt/NBTTagCompound;)V",
            at = @At("RETURN")
    )
    private void srpmixins_migrateAdaptationCapability(NBTTagCompound compound, CallbackInfo ci) {
        AdaptationHandler.migrateLegacyCapability((ItemStack) (Object) this, compound);
    }
}
