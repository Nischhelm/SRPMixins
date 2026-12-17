package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityAta;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ClientFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(EntityAta.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ClientFixes.DIR, defaultEnabled = true,
        name = ClientFixes.FIX_GNAT_CLIENT_CRASH
)
public abstract class GnatNetworkFix extends Entity {
    public GnatNetworkFix(World worldIn) {
        super(worldIn);
    }

    @Inject(
            method = "onLivingUpdate",
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/entity/monster/inborn/EntityAta;lifespan:I", remap = false, ordinal = 0),
            cancellable = true
    )
    private void srpmixins_fixGnatClientNetwork(CallbackInfo ci){
        if(this.world.isRemote) ci.cancel();
    }
}
