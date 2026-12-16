package srpmixins.mixin.spawning;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityVesta;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityVesta.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_COLONY_CARRIER_TYPE_ID
)
public abstract class ColonyCarrierTypeIdFix extends EntityParasiteBase {
    public ColonyCarrierTypeIdFix(World worldIn) {
        super(worldIn);
    }

    @Inject(
            method = "<init>",
            at = @At(value = "TAIL"),
            remap = false
    )
    private void srpmixins_fixColCarrierTypeId(World worldIn, CallbackInfo ci){
        this.type = 63;
    }
}
