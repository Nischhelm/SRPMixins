package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPPacketHandler;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.fml.relauncher.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ParaBiomeFixes;
import srpmixins.network.SRPMixinsPacketBiomeChange;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPPacketHandler.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeFixes.DIR, defaultEnabled = true,
        name = ParaBiomeFixes.FIX_SRP_BIOME_PACKET
)
public abstract class RegisterBiomePacket {
    @Shadow(remap = false) public static int nextID() { return 0;}

    @Inject(
            method = "init",
            at = @At("TAIL"),
            remap = false
    )
    private static void srpmixins_registerBiomePacket(CallbackInfo ci){
        SRPMain.network.registerMessage(SRPMixinsPacketBiomeChange.Handler.class, SRPMixinsPacketBiomeChange.class, nextID(), Side.CLIENT);
    }
}
