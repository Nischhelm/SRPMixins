package srpmixins.mixin.spawning.entirefix;

import com.dhanantry.scapeandrunparasites.network.SRPCommandRoot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.command.ICommandSender;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.event.WorldMobCapEvent;
import srpmixins.util.ParasiteCreatureType;

import java.util.Collections;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPCommandRoot.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_SPAWNING_ENTIRELY
)
public abstract class SRPCommandRootMixin {

    @WrapOperation(
            method = "execute",
            at = @At(value = "INVOKE", target = "Ljava/lang/StringBuilder;append(I)Ljava/lang/StringBuilder;" ,ordinal = 1)
    )
    private StringBuilder srpmixins_modifyMobCap(
            StringBuilder instance,
            int mobCap,
            Operation<StringBuilder> original,
            @Local(name = "count") int count,
            @Local(argsOnly = true) ICommandSender sender
    ){
        WorldMobCapEvent event = new WorldMobCapEvent(sender.getEntityWorld(), ParasiteCreatureType.PARASITE, Collections.emptySet(), 0, 0, mobCap);
        MinecraftForge.EVENT_BUS.post(event);
        return original.call(instance, event.getMobCap());
    }
}