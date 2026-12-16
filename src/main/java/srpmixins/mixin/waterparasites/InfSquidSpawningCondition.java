package srpmixins.mixin.waterparasites;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(EntityInfSquid.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.ENABLE_WATER_SPAWNS
)
public abstract class InfSquidSpawningCondition extends EntityParasiteBase {
    public InfSquidSpawningCondition(World worldIn) {
        super(worldIn);
    }

    @ModifyReturnValue(
            method = "getCanSpawnHere",
            at = @At("RETURN")
    )
    public boolean getCanSpawnHere(boolean original) {
        if(!original) return false;
        if(this.world.getDifficulty() == EnumDifficulty.PEACEFUL || SRPConfig.spawnDays > (int) this.world.getWorldTime()) return false;

        if ((SRPConfigSystems.useEvolution && this.phaseCreated >= SRPConfigSystems.evolutionSpawningIgnoreSunlight)
                ||
            (!SRPConfigSystems.useEvolution && SRPConfig.ignoreL)
        )
            return this.isValidLightLevelTwo();
        else
            return this.isValidLightLevelOne();
    }
}
