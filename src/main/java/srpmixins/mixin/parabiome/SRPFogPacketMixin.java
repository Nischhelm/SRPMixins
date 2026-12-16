package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.network.SRPPacketFog;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import fermiumbooter.annotations.MixinConfig;
import srpmixins.Tags;
import srpmixins.client.SRPFog;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.injection.Redirect;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPPacketFog.Handler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.SMOOTH_PARASITIC_BIOME_FOG
)
public abstract class SRPFogPacketMixin {
    @Redirect(
            method = "handle",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/util/handlers/SRPEventHandlerBus;fog:F", opcode = Opcodes.PUTSTATIC),
            remap = false
    )
    private void srpmixins$receiveFog(float density) {
        SRPEventHandlerBus.fog = density;
        SRPFog.State.receive(density);
    }
}
