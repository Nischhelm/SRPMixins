package srpmixins.mixin.configmigration;

import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.ConfigFixes;
import srpmixins.config.srpmigration.SRPConfigMigration;
import srpmixins.util.SupportsLatestSRP;

import java.io.File;

@SupportsLatestSRP
@Mixin({SRPConfig.class, SRPConfigMobs.class, SRPConfigSystems.class, SRPConfigWorld.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ConfigFixes.DIR, defaultEnabled = true,
        name = ConfigFixes.MIGRATE_SRP_CONFIGS
)
public abstract class SRPConfigMigrationMixin {

    @WrapOperation(
            method = "initConfig",
            at = @At(value = "NEW", target = "(Ljava/io/File;)Lnet/minecraftforge/common/config/Configuration;"),
            remap = false
    )
    private static Configuration srpmixins_migrateConfig(File file, Operation<Configuration> original) {
        return SRPConfigMigration.loadAndMigrate(file, SRPConfigMigration.getInstalledSRPVersion());
    }

    @Inject(
            method = "initConfig",
            at = @At("TAIL"),
            remap = false
    )
    private static void srpmixins_saveMigratedConfig(FMLPreInitializationEvent e, CallbackInfo ci) {
        SRPConfigMigration.saveMigrated();
    }
}
