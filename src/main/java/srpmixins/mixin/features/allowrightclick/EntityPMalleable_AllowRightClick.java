package srpmixins.mixin.features.allowrightclick;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.VariousFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityPMalleable.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = VariousFixes.DIR, defaultEnabled = true,
        name = VariousFixes.FIX_RIGHT_CLICKING_PARASITE_ENTITIES
)
public abstract class EntityPMalleable_AllowRightClick extends EntityParasiteBase {
    public EntityPMalleable_AllowRightClick(World worldIn) {
        super(worldIn);
    }

    // Replace client always returning true with a super call
    @ModifyReturnValue(
            method = "processInteract",
            at = @At(value = "RETURN", ordinal = 0)
    )
    public boolean srpmixins_rightClickAdapted(boolean original, EntityPlayer player, EnumHand hand){
        return super.processInteract(player, hand);
    }
}
