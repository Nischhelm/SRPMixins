package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.ItemTweaks;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(SRPWorldData.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ItemTweaks.DIR, defaultEnabled = true,
        name = ItemTweaks.NODE_COMPASS_MAX_DISTANCE,
        condition = MixinConfig.Condition.NOT_EMPTY
)
public interface SRPWorldDataAccessor {
    @Invoker(value = "convertDayToAgeNode", remap = false)
    int invokeConvertDayToAgeNode(int zeroAnyway, int daysExisted);
}
