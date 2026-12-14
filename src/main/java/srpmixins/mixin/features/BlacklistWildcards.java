
package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.VariousTweaks;

@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousTweaks.DIR, defaultEnabled = false,
        name = VariousTweaks.SRP_BLACKLISTS_ARE_WILDCARD_ABLE
)
public abstract class BlacklistWildcards {
    @Inject(
            method = "checkName",
            at = @At(value = "HEAD"),
            cancellable = true,
            remap = false
    )
    private static void srpmixins_wildcard(String name, String[] list, boolean inverted, CallbackInfoReturnable<Boolean> cir){
        //SRP checkName function returns true if name is in blacklist (or name is not in whitelist)
        //Name could be "isBlacklisted"/"isNotWhitelisted"
        if(name.contains(":")) {
            String modName = name.split(":")[0] + ":*";

            for (String line : list) {
                if (line.endsWith(":*")) {
                    if (modName.equals(line)) {
                        cir.setReturnValue(!inverted);
                        return;
                    }
                } else {
                    if (name.equals(line)){
                        cir.setReturnValue(!inverted);
                        return;
                    }
                }
            }

            cir.setReturnValue(inverted);
        }
    }
}