package srpmixins.mixin.weaponfixes;

import com.dhanantry.scapeandrunparasites.item.tool.WeaponMeleeMaul;
import com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.WeaponFixes;
import srpmixins.util.SRPVersions;


// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.3")
@Mixin(WeaponMeleeMaul.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = WeaponFixes.DIR, defaultEnabled = true,
        name = WeaponFixes.FIX_SENTIENT_MAUL_LANG_KEY
)
public abstract class SentientMaulLangKeyFix extends WeaponToolMeleeBase {
    public SentientMaulLangKeyFix(ToolMaterial material, String name, double attackspeed, float range, float attackD, boolean fear, byte id) {
        super(material, name, attackspeed, range, attackD, fear, id);
    }

    @ModifyArg(
            method = "addInformation",
            at = @At(value = "INVOKE", target = "Ljava/lang/StringBuilder;append(I)Ljava/lang/StringBuilder;")
    )
    private int srpmixins_modifyLangkeys(int i) {
        if(i == 10) return 69;
        if(i == 100) return 169;
        return i;
    }
}
