package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHost;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHostII;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(value = {EntityHost.class, EntityHostII.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.FIX_HOST_HERD_EMERGED_ATTACKS
)
public abstract class HostEmergedAttacks extends Entity {
    public HostEmergedAttacks(World worldIn) {
        super(worldIn);
    }

    @Shadow(remap = false) public abstract boolean getBurrowed();
    @Shadow(remap = false) private boolean skillshockwave;
    @Shadow(remap = false) private int border;

    //getBurrowed() is true while emerging/emerged, the mob is fully out once it's taller than 1 block
    private boolean srpmixins$isEmerged() {
        return this.getBurrowed() && this.height > 1F;
    }

    //spawnRupters only runs if !getBurrowed()
    @ModifyExpressionValue(
            method = "spawnRupters",
            at = @At(value = "INVOKE", target = "getBurrowed()Z"),
            remap = false
    )
    private boolean srpmixins_summonOnlyWhenEmerged(boolean burrowed) {
        return !this.srpmixins$isEmerged();
    }

    //second roll is the targetless random summon in the else branch
    @ModifyExpressionValue(
            method = "spawnRupters",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 1),
            remap = false
    )
    private int srpmixins_noRandomSummon(int roll) {
        return 1;
    }

    @WrapMethod(method = "shockwave", remap = false)
    private void srpmixins_shockwaveOnlyWhenDugDown(Operation<Void> original) {
        if (this.getBurrowed()) {
            this.skillshockwave = true;
            this.border = 0;
            return;
        }
        original.call();
    }

    @WrapMethod(method = "attackEntityAsMobAOE", remap = false)
    private boolean srpmixins_aoeOnlyWhenEmerged(Entity entityIn, Operation<Boolean> original) {
        if (!this.srpmixins$isEmerged()) return false;
        return original.call(entityIn);
    }
}
