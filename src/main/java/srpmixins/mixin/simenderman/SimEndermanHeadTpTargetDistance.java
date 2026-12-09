package srpmixins.mixin.simenderman;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.EndermenTweaks;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityInfEndermanHead.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = EndermenTweaks.DIR, defaultEnabled = true,
        name = EndermenTweaks.MODIFY_ASSIM_FERAL_ENDERMEN_TARGET_TP_RADIUS
)
public abstract class SimEndermanHeadTpTargetDistance extends EntityLivingBase {
    @Shadow(remap = false) protected abstract boolean teleportTo(double x, double y, double z);

    public SimEndermanHeadTpTargetDistance(World worldIn) {
        super(worldIn);
    }

    @WrapMethod(method = "teleportToPos", remap = false)
    protected boolean srpmixins_teleportToPos(double x, double y, double z, double dis, Operation<Boolean> original) {
        double radius = MathHelper.nextDouble(this.rand, ConfigHandler.tweaks.mobs.endermen.simmermenTpDistanceFromTargetMin, ConfigHandler.tweaks.mobs.endermen.simmermenTpDistanceFromTargetMax);
        double angle = this.rand.nextDouble() * Math.PI * 2.;

        double xNew = x + radius * Math.cos(angle);
        double zNew = z + radius * Math.sin(angle);

        return this.teleportTo(xNew, y, zNew);
    }
}