package srpmixins.mixin.parabiome;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.ParaBiomeTweaks;
import srpmixins.util.SRPVersions;

//SRP 1.10+ ties these checks to its day counter, which also ages nodes/colonies, so they get their own timer here
@SRPVersions(since = "1.10.0")
@Mixin(SRPEventHandlerBus.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ParaBiomeTweaks.DIR, defaultEnabled = true,
        name = ParaBiomeTweaks.NODE_COLONY_REMOVAL_CHECK_FREQUENCY,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public class NodeColonyResetFixLatest {
    @Inject(method = "worldTick", at = @At("HEAD"), remap = false)
    private void srpmixins_checkMoreOften(TickEvent.WorldTickEvent event, CallbackInfo ci){
        if(event.phase != TickEvent.Phase.START || event.world.isRemote) return;
        if(event.world.getTotalWorldTime() % Math.max(1, ConfigHandler.tweaks.parabiome.nodeColonyResetCheckFrequency) != 0) return;
        if(SRPConfigWorld.coloniesActivated) ParasiteEventWorld.checkColonyStatus(event.world);
        if(SRPConfigWorld.nodesActivated) ParasiteEventWorld.checkNodeStatus(event.world);
    }
}
