package srpmixins.config.folders.fixes;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class ParaBiomeFixes {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.biomespreadlimit.json", () -> !SRPMixinsConfigHandler.fixes.parabiome.biomeSpreadOverhaul && SRPMixinsConfigHandler.fixes.parabiome.fixBiomeSpreadingLimit);
    }

    @Config.Comment("Fully overhauls the parasite biome spread logic to make it more performant. If there are other mods that use mixins with the biome spread system, there will be incompatibilities.\n" +
            "Includes a fix for ore blocks turning into Pestilent Ore Blocks.\n" +
            "Incompatible with Cotesia Glomerata")
    @Config.Name("Biome Spread Performance Overhaul")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.biomespreadoverhaul.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "srpcotesia", desired = false, reason = "Disable \"Biome Spread Performance Overhaul\"!", warnIngame = false)
    @Order(0)
    public boolean biomeSpreadOverhaul = true;

    @Config.Comment("SRParasites.cfg has two options for para biome spreading speed (cooldown+block limit), but those don't get applied. Set to true to fix that")
    @Config.Name("Fix Parasitic Biome spreading limit")
    @Order(1)
    public boolean fixBiomeSpreadingLimit = false;

    @Config.Comment("Parasite Bush and Vines will force load chunks when a parasite biome is growing. This stops the force loading. Moved from RLMixins (thanks fonny!)")
    @Config.Name("Fix Parasite Bush Generation Lag")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.parasitebushgen.json", defaultValue = true)
    @Order(2)
    public boolean fixBiomeBushLag = true;

    @Config.Comment("SRP sends a new network packet for every individual block position that gets turned into parasitic biome or back to plains. This fix sends one bigger packet instead, for performance.")
    @Config.Name("Fix SRP Biome Packet")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.biomepacket.json", defaultValue = true)
    @Order(3)
    public boolean fixBiomePacket = true;

    @Config.Comment("Colony buildings (and the flesh pillars they stand on) no longer overwrite node/colony cores or source portals.\n" +
            "Without this, colonies can replace their own core while building.")
    @Config.Name("Fix Colony Buildings Replacing Cores")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.colonycoreprotection.json", defaultValue = true)
    @Order(4)
    public boolean fixColonyBuildingsReplacingCores = true;

    @Config.Comment("Colony buildings fill their floors by walking outwards until they hit their own wall.\n" +
            "If that wall has a gap, the walk never ends and freezes the server. This limits it to 14 blocks.")
    @Config.Name("Fix Colony Building Endless Floor")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.colonyfloorloopfix.json", defaultValue = true)
    @Order(5)
    public boolean fixColonyBuildingEndlessFloor = true;
}
