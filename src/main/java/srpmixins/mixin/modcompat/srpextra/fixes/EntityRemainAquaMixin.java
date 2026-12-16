package srpmixins.mixin.modcompat.srpextra.fixes;

import energon.srpextra.entity.tile.EntityGoreAqua;
import energon.srpextra.entity.tile.EntityRemainAqua;
import fermiumbooter.annotations.MixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import srpmixins.Tags;
import srpmixins.config.folders.modcompat.SRPExtraCompatConfig;
import srpmixins.util.SRPVersions;

@SRPVersions(until = "1.10.0")
@Mixin({EntityRemainAqua.class, EntityGoreAqua.class})
@MixinConfig.ConfigToggle(file = Tags.MODID, category = SRPExtraCompatConfig.DIR, defaultEnabled = false,
        name = SRPExtraCompatConfig.FIX_SERVERSIDE_DAMAGEANI_ISSUES
)
@MixinConfig.CompatHandling(
        modid = "srpextra",
        desired = true,
        reason = "Mod Compat for SRPExtra, requires SRPExtra",
        warnIngame = false,
        targetVersionRange = "[0.6.2]"
)
public abstract class EntityRemainAquaMixin {
    @SuppressWarnings("unused")
    public int damageAni = 5; //makes this also exist serverside, otherwise crash
}
