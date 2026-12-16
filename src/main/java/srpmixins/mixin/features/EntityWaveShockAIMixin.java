package srpmixins.mixin.features;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityWave;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityWaveShock;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.fixes.SpawningFixes;
import srpmixins.util.SRPVersions;

// fixed in SRP 1.10.x
@SRPVersions(until = "1.10.0")
@Mixin(value = {
        EntityWaveShock.class,
        EntityWave.class
})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SpawningFixes.DIR, defaultEnabled = true,
        name = SpawningFixes.FIX_WAVE_ENTITIES_EARLY_DEATH
)
public abstract class EntityWaveShockAIMixin extends EntityParasiteBase {
    public EntityWaveShockAIMixin(World worldIn) {
        super(worldIn);
    }

    @Override
    public void applyBonuses(int colony, int node, byte phase) {
        //don't add extra targeting AIs
        //also skips colony and node bonus but those attributes don't matter for wave entities anyway
    }
}
