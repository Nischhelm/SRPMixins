package srpmixins.mixin.cothtweaks;

import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.CothFixes;
import srpmixins.config.providers.SRPMobConfigProvider;
import srpmixins.util.customphasemechanics.EnumSRPSaveDataMethod;
import srpmixins.util.customphasemechanics.SRPSaveDataInterface;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = CothFixes.DIR, defaultEnabled = true,
        name = CothFixes.FIX_SIM_ADVENTURER_POINTS
)
public abstract class AssimPlayerFix {
    @Inject(
            method = "playerDeath",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private void srpmixins_increaseAssimilatedCountForSimAdventurer(LivingDeathEvent event, CallbackInfo ci){
        SRPSaveDataInterface.get(event.getEntity().world, (EntityPlayer) event.getEntityLiving(), null, EnumSRPSaveDataMethod.INC_ASSIMCOUNT).addNumberIDDataSpawn(SRPMobConfigProvider.mobNameToParaIdMap.get("sim_adventurer"));
    }
}
