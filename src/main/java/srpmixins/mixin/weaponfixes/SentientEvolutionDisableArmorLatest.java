package srpmixins.mixin.weaponfixes;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.WeaponTweaks;

import java.util.List;
import srpmixins.util.SRPVersions;

//SRP 1.10+ evolves living armor from the damage it blocks
@SRPVersions(since = "1.10.0")
@Mixin(WeaponToolArmorBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = WeaponTweaks.DIR, defaultEnabled = false,
        name = WeaponTweaks.DISABLE_SENTIENT_EVOLUTION_MECHANIC
)
public abstract class SentientEvolutionDisableArmorLatest {
    @WrapOperation(
            method = "onUpdate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;getInteger(Ljava/lang/String;)I")
    )
    private int srpmixins_disableEvolve(NBTTagCompound instance, String key, Operation<Integer> original){
        return 0;
    }

    //The first two lines are the evolution counter and an empty line, the adaptations come after
    @WrapWithCondition(
            method = "addInformation",
            at = {
                    @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 0, remap = false),
                    @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 1, remap = false)
            }
    )
    @SideOnly(Side.CLIENT)
    private boolean srpmixins_removeEvolutionTooltip(List<String> tooltip, Object line) {
        return false;
    }
}
