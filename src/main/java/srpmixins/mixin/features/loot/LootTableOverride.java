package srpmixins.mixin.features.loot;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import fermiumbooter.annotations.MixinConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import srpmixins.Tags;
import srpmixins.config.folders.tweaks.ItemTweaks;
import srpmixins.config.providers.LootPoolProvider;
import srpmixins.util.SupportsLatestSRP;

@SupportsLatestSRP
@Mixin(EntityParasiteBase.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = ItemTweaks.DIR, defaultEnabled = false,
        name = ItemTweaks.USE_VANILLA_LOOT_TABLES
)
public abstract class LootTableOverride extends EntityLiving {
    public LootTableOverride(World worldIn) {
        super(worldIn);
    }

    @Shadow(remap = false) public abstract int getParasiteIDRegister();

    @Override
    public ResourceLocation getLootTable(){
        return LootPoolProvider.lootTableLocations.get(this.getParasiteIDRegister());
    }
}
