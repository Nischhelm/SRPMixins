package srpmixins.config.folders.fixes;

import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

import java.util.List;

@MixinConfig(name = Tags.MODID)
public class PhaseFixes {
    @Config.Comment("Limit point reduction from parasite kills to the min point value for each phase, stopping unintended phase decreases")
    @Config.Name("Fix phase point reduction")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.pointreductionlimit.json", defaultValue = true)
    @Order(0)
    public boolean limitPointReduction = true;

    @Config.Comment("SRP sometimes gets Evolution Data on clientside which overrides the current evolution phase in single player. Enable to stop this from happening")
    @Config.Name("Fix Phase Resets")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.phaseresetfix.json", defaultValue = true)
    @Order(1)
    public boolean fixPhaseResets = true;

    @Config.Comment("SRP doesn't prevent getting Node Data on clientside which would override the current node/colony data in single player. Nothing in SRP code actually does that, but SRP addon mods might. Enable to prevent this from happening.")
    @Config.Name("Fix Node Resets")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.noderesetfix.json", defaultValue = true)
    @Order(2)
    public boolean fixNodeResets = true;

    @Config.Comment("If Adapted mobs spawn and instantly despawn again due to distance to a player, SRP still gives players point penalty. This fixes it.")
    @Config.Name("Fix Adapted Penalty on Instant Despawn")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.adaptedinstadespawnpenalty.json", defaultValue = true)
    @Order(3)
    public boolean fixAdaptedPenaltyInstantDespawn = true;

    @Config.Comment("Allows using parasite names instead of ids for the SRParasitesSystems.cfg \"Evolution Parasite Lock List\".\n" +
            "Also checks for currphase >= lockphase instead of only currphase == lockphase as SRP does (only matters when using commands or high dim starting phases).")
    @Config.Name("Fix Parasites Unlocking")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(lateMixin = "mixins.srpmixins.srp.fixparaunlocking.json", defaultValue = true)
    @Order(4)
    public boolean unlockOnHigherPhases = true;
}
