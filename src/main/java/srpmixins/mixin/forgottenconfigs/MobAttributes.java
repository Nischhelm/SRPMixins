package srpmixins.mixin.forgottenconfigs;

import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(SRPAttributes.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.USE_FORGOTTEN_CONFIGS
)
public class MobAttributes {
    @Shadow(remap = false) public static double ATA_HEALTH;
    @Shadow(remap = false) public static double ATA_ARMOR;
    @Shadow(remap = false) public static double ATA_ATTACK_DAMAGE;
    @Shadow(remap = false) public static double ATA_KD_RESISTANCE;

    @Shadow(remap = false) public static double IKI_HEALTH;
    @Shadow(remap = false) public static double IKI_ARMOR;
    @Shadow(remap = false) public static double IKI_ATTACK_DAMAGE;
    @Shadow(remap = false) public static double IKI_KD_RESISTANCE;

    @Shadow(remap = false) public static double GOTHOL_HEALTH;
    @Shadow(remap = false) public static double GOTHOL_ARMOR;
    @Shadow(remap = false) public static double GOTHOL_DAMAGE;
    @Shadow(remap = false) public static double GOTHOL_KD_RESISTANCE;

    @Shadow(remap = false) public static double HIGOLEM_HEALTH;
    @Shadow(remap = false) public static double HIGOLEM_ARMOR;
    @Shadow(remap = false) public static double HIGOLEM_ATTACK_DAMAGE;
    @Shadow(remap = false) public static double HIGOLEM_KD_RESISTANCE;

    @Shadow(remap = false) public static double KOL_HEALTH;
    @Shadow(remap = false) public static double KOL_ARMOR;
    @Shadow(remap = false) public static double KOL_ATTACK_DAMAGE;
    @Shadow(remap = false) public static double KOL_KD_RESISTANCE;

    @Shadow(remap = false) public static double FERBEAR_HEALTH;
    @Shadow(remap = false) public static double FERBEAR_ARMOR;
    @Shadow(remap = false) public static double FERBEAR_ATTACK_DAMAGE;
    @Shadow(remap = false) public static double FERBEAR_KD_RESISTANCE;

    @Inject(method = "init", at = @At(value = "TAIL"), remap = false)
    private static void srpmixins_useMobAttributes(CallbackInfo ci){
        ATA_HEALTH *= (SRPConfig.globalHealthMultiplier * SRPConfigMobs.ataHealthMultiplier);
        ATA_ARMOR *= (SRPConfig.globalArmorMultiplier * SRPConfigMobs.ataArmorMultiplier);
        ATA_ATTACK_DAMAGE *= (SRPConfig.globalDamageMultiplier * SRPConfigMobs.ataDamageMultiplier);
        ATA_KD_RESISTANCE *= (SRPConfig.globalKDResistanceMultiplier * SRPConfigMobs.ataKDResistanceMultiplier);

        IKI_HEALTH *= (SRPConfig.globalHealthMultiplier * SRPConfigMobs.ikiHealthMultiplier);
        IKI_ARMOR *= (SRPConfig.globalArmorMultiplier * SRPConfigMobs.ikiArmorMultiplier);
        IKI_ATTACK_DAMAGE *= (SRPConfig.globalDamageMultiplier * SRPConfigMobs.ikiDamageMultiplier);
        IKI_KD_RESISTANCE *= (SRPConfig.globalKDResistanceMultiplier * SRPConfigMobs.ikiKDResistanceMultiplier);

        GOTHOL_HEALTH *= (SRPConfig.globalHealthMultiplier * SRPConfigMobs.gotholHealthMultiplier);
        GOTHOL_ARMOR *= (SRPConfig.globalArmorMultiplier * SRPConfigMobs.gotholArmorMultiplier);
        GOTHOL_DAMAGE *= (SRPConfig.globalDamageMultiplier * SRPConfigMobs.gotholDamageMultiplier);
        GOTHOL_KD_RESISTANCE *= (SRPConfig.globalKDResistanceMultiplier * SRPConfigMobs.gotholKDResistanceMultiplier);

        HIGOLEM_HEALTH *= (SRPConfig.globalHealthMultiplier * SRPConfigMobs.higolemHealthMultiplier);
        HIGOLEM_ARMOR *= (SRPConfig.globalArmorMultiplier * SRPConfigMobs.higolemArmorMultiplier);
        HIGOLEM_ATTACK_DAMAGE *= (SRPConfig.globalDamageMultiplier * SRPConfigMobs.higolemDamageMultiplier);
        HIGOLEM_KD_RESISTANCE *= (SRPConfig.globalKDResistanceMultiplier * SRPConfigMobs.higolemKDResistanceMultiplier);

        KOL_HEALTH *= (SRPConfig.globalHealthMultiplier * SRPConfigMobs.kolHealthMultiplier);
        KOL_ARMOR *= (SRPConfig.globalArmorMultiplier * SRPConfigMobs.kolArmorMultiplier);
        KOL_ATTACK_DAMAGE *= (SRPConfig.globalDamageMultiplier * SRPConfigMobs.kolDamageMultiplier);
        KOL_KD_RESISTANCE *= (SRPConfig.globalKDResistanceMultiplier * SRPConfigMobs.kolKDResistanceMultiplier);

        FERBEAR_HEALTH *= (SRPConfig.globalHealthMultiplier * SRPConfigMobs.ferbearHealthMultiplier);
        FERBEAR_ARMOR *= (SRPConfig.globalArmorMultiplier * SRPConfigMobs.ferbearArmorMultiplier);
        FERBEAR_ATTACK_DAMAGE *= (SRPConfig.globalDamageMultiplier * SRPConfigMobs.ferbearDamageMultiplier);
        FERBEAR_KD_RESISTANCE *= (SRPConfig.globalKDResistanceMultiplier * SRPConfigMobs.ferbearKDResistanceMultiplier);
    }

    @Inject(
            method = "reset",
            at = @At("TAIL"),
            remap = false
    )
    private static void srpmixins_resetForgottenMobAttributes(CallbackInfo ci){
        ATA_HEALTH = 5.0D;
        ATA_ARMOR = 2.0D;
        ATA_ATTACK_DAMAGE = 5.0D;
        ATA_KD_RESISTANCE = 0.6D;

        IKI_HEALTH = 45.0D;
        IKI_ARMOR = 9.0D;
        IKI_ATTACK_DAMAGE = 15.0D;
        IKI_KD_RESISTANCE = 0.7D;

        GOTHOL_HEALTH = 30.0D;
        GOTHOL_DAMAGE = 25.0D;
        GOTHOL_ARMOR = 5.0D;
        GOTHOL_KD_RESISTANCE = 0.95D;

        //Kol and HiGolem are not forgotten here (not that it matters)

        FERBEAR_HEALTH = 38.0D;
        FERBEAR_ARMOR = 8.0D;
        FERBEAR_ATTACK_DAMAGE = 15.0D;
        FERBEAR_KD_RESISTANCE = 0.8D;
    }
}
