package srpmixins.mixin.forgottenconfigs;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(value = EntityParasiteBase.class, priority = 900)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.USE_FORGOTTEN_CONFIGS
)
public abstract class KillCountPlus {
    @Shadow(remap = false) protected double killcount;

    @ModifyExpressionValue(
            method = "onLivingUpdate",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;phaseCreated:B", remap = false)
    )
    private byte srpmixins_useAllKillCountConfigs(byte phaseCreated){
        switch (phaseCreated){
            case 9: this.killcount += SRPConfigSystems.phaseKillCountPlusNine; break;
            case 10: this.killcount += SRPConfigSystems.phaseKillCountPlusTen; break;
        }
        return phaseCreated;
    }
}
