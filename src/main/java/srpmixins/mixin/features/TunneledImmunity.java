package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHost;
import com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityHostII;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SupportsLatestSRP;

//Tozoons only tunnel in SRP 1.9.21, see TunneledImmunityTozoon
@SupportsLatestSRP
@Mixin(value = {EntityHost.class, EntityHostII.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.FIX_TUNNELED_PARASITE_IMMUNITY
)
public abstract class TunneledImmunity extends Entity {
    public TunneledImmunity(World worldIn) {
        super(worldIn);
    }

    @Shadow(remap = false) public abstract boolean getBurrowed();

    //getBurrowed() is true while emerging/emerged, SRP counts it as tunneled once it's back below 1 block height
    @WrapMethod(method = "attackEntityFrom")
    private boolean srpmixins_immuneWhileTunneled(DamageSource source, float amount, Operation<Boolean> original) {
        if (!this.getBurrowed() && this.height < 1F && source != DamageSource.OUT_OF_WORLD) return false;
        return original.call(source, amount);
    }
}
