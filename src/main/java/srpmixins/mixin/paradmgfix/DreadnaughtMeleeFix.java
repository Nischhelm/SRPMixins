package srpmixins.mixin.paradmgfix;

import com.dhanantry.scapeandrunparasites.entity.monster.ancient.EntityOronco;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.fixes.DamageFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.10")
@Mixin(EntityOronco.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = DamageFixes.DIR, defaultEnabled = true,
        name = DamageFixes.FIX_MELEE_AURA_AND_HOMING_MISSILE_DAMAGE
)
public abstract class DreadnaughtMeleeFix extends EntityMob {
    public DreadnaughtMeleeFix(World worldIn) {
        super(worldIn);
    }

    @Inject(
            method = "applyEntityAttributes",
            at = @At(value = "TAIL")
    )
    private void srpmixins_fixMeleeAuraDmg(CallbackInfo ci){
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(ConfigHandler.fixes.damage.dreadnaughtMeleeDamage * SRPConfig.globalDamageMultiplier);
    }
}
