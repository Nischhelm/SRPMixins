package srpmixins.mixin.weaponfixes;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import srpmixins.config.ConfigHandler;

import java.util.Arrays;
import java.util.List;
import srpmixins.util.SupportsLatestSRP;


@SupportsLatestSRP
@Mixin(WeaponToolMeleeBase.class)
public abstract class WeaponAtkSpeed {
    @Unique private static final List<String> SRPMIXINS$WEAPONNAMES = Arrays.asList( //this is by their byte id given in <init>
        "Living Scythe", //id 1, idx 0
        "Sentient Scythe",
        "Living Axe",
        "Sentient Axe",
        "Living Sword",
        "Sentient Sword",
        "Living Cleaver",
        "Sentient Cleaver",
        "Living Maul",
        "Sentient Maul",
        "Living Lance",
        "Sentient Lance" //id 12, idx 11
    );
    
    @ModifyVariable(
            method = "<init>",
            at = @At(value = "LOAD"),
            name = "attackspeed",
            remap = false
    )
    private double srpmixins_modifyAtkSpeed(double origAttackSpeed, @Local(argsOnly = true) byte id) {
        String weaponName = SRPMIXINS$WEAPONNAMES.get(id-1);
        if(!ConfigHandler.tweaks.weapons.attackSpeeds.containsKey(weaponName))
            return origAttackSpeed;
        else
            return ConfigHandler.tweaks.weapons.attackSpeeds.get(weaponName) - 4.0D;
    }
}
