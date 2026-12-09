
package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.VariousTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousTweaks.DIR, defaultEnabled = false,
        name = VariousTweaks.SRP_BLACKLISTS_ARE_WILDCARD_ABLE
)
public abstract class BlacklistWildcards {
    @WrapMethod(
            method = "checkName",
            remap = false
    )
    private static boolean srpmixins_wildcard(String name, String[] list, boolean inverted, Operation<Boolean> original){
        //SRP checkName function returns true if name is in blacklist (or name is not in whitelist)
        //Name could be "isBlacklisted"/"isNotWhitelisted"
        if(name == null || !name.contains(":")) return original.call(name, list, inverted);

        String modName = name.split(":")[0] + ":*";

        for (String line : list) {
            if (line.endsWith(":*")) {
                if (modName.equals(line)) return !inverted;
            } else {
                if (name.equals(line)) return !inverted;
            }
        }

        return inverted;
    }
}