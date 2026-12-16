package srpmixins.mixin.morescents;

import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.MoreScentsConfig;
import srpmixins.config.providers.MoreScentsConfigProvider;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin(EntityRof.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = MoreScentsConfig.DIR, defaultEnabled = false,
        name = MoreScentsConfig.ENABLE_MORE_SCENTS
)
public abstract class EntityRofMixin_MoreScents extends EntityLivingBase {
    public EntityRofMixin_MoreScents(World worldIn) {
        super(worldIn);
    }

    @Shadow(remap = false) public byte dangerArea;

    @ModifyReturnValue(method = "getMob", at = @At(value = "RETURN"), remap = false)
    private String srpmixins_modifyScentSpawnListsViaMoreScents(String original){
        return MoreScentsConfigProvider.getRandomWaveSpawnListEntry(this.getRNG(), this.dangerArea);
    }
}
