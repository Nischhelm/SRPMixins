package srpmixins.mixin.deterrenttweaks;

import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.InfestationTweaks;
import srpmixins.util.SupportsLatestSRP;

//@Pseudo as BeckonBlockInfestation only exists in SRP 1.10+
@SupportsLatestSRP
@Pseudo
@Mixin(targets = {
        "com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld",
        "com.dhanantry.scapeandrunparasites.util.convert.BeckonBlockInfestation"
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = InfestationTweaks.DIR, defaultEnabled = false,
        name = InfestationTweaks.STOP_INFESTED_BLOCK_BECKON_DESPAWN
)
public abstract class StopInfestedBeckonDespawn {
    @WrapWithCondition(
            method = {"canInfestBlock", "spawnBeckonFromInfestation"},
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/monster/deterrent/nexus/EntityVenkrol;cannotDespawn(Z)V"),
            remap = false
    )
    private static boolean srpmixins_stopInfestedBeckonDespawn(EntityVenkrol instance, boolean b){
        return false; //beckons spawned by infested blocks can (also) not despawn
    }
}
