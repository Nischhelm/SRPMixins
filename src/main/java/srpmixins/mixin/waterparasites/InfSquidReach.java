package srpmixins.mixin.waterparasites;

import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;
import srpmixins.config.folders.tweaks.WaterParasiteTweaks;

@Mixin(EntityInfSquid.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = WaterParasiteTweaks.DIR, defaultEnabled = true,
        name = WaterParasiteTweaks.ASSIMILATED_SQUID_ATTACK_RANGE,
        condition = MixinConfig.Condition.GREATER_OR_EQUAL, toCompare = "0"
)
public abstract class InfSquidReach {
    @ModifyArgs(
            method = "initEntityAI",
            at = @At(value = "INVOKE", target = "Lcom/dhanantry/scapeandrunparasites/entity/ai/EntityAIAttackMeleeNotGround;<init>(Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityParasiteBase;DDDZI)V")
    )
    private void srpmixins_reduceInfSquidReach(Args args){
        args.set(1, ConfigHandler.tweaks.mobs.waterParasites.infSquidAttackRange); // = new EntityAIAttackMeleeNotGround(this, configValue, SRPConfig.primitiveFollow, 0.05, false, 0)
    }
}
