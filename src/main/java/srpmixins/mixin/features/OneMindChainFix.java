package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(ParasiteEventEntity.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.FIX_ONE_MIND_LAG_SPIKES
)
public abstract class OneMindChainFix {
    @WrapOperation(
            method = "alertOthers",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/util/ParasiteEventEntity;alertOthers(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/world/World;I)Z"),
            remap = false
    )
    private static boolean srpmixins_onlyChainIfTargetSet(EntityParasiteBase pin, EntityLivingBase target, World world, int loop, Operation<Boolean> original) {
        //A parasite without a living attack target counts as not alerted yet and would get alerted again further down the chain
        EntityLivingBase pinTarget = pin.getAttackTarget();
        if (pinTarget == null || !pinTarget.isEntityAlive()) return false;
        return original.call(pin, target, world, loop);
    }
}
