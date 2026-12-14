package srpmixins.config.folders.fixes;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class VariousFixes {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.scentperformance.json"); //TODO: overhaul scents and make toggles
    }

    @Config.Comment("Some parasites have broken right click handling. When looking at them, all right click actions such as raising shields and drinking potions will get cancelled. This fixes it.")
    @Config.Name("Fix Right Clicking Parasite Entities")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.parasiterightclickfix.json", defaultValue = true)
    @Order(0)
    public boolean fixParasiteMobRightClick = true;

    @Config.Comment("Fixes Parasites with Tendrils regaining them on chunk reload. Also fixes Assimilated Enderdragon regaining its head the same way.")
    @Config.Name("Fix Paras Regaining Tendrils")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.tendrilfix.json", defaultValue = true)
    @Order(1)
    public boolean fixTendrilRegain = true;

    @Config.Comment("Parasites can't break blocks with zero hardness (slime, tnt etc). This fixes it.")
    @Config.Name("Fix Zero Hardness Break")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.zerohardnessbreak.json", defaultValue = true)
    @Order(2)
    public boolean fixZeroHardness = true;

    @Config.Comment("Disables the automatic debug log spam for Scent Entities")
    @Config.Name("Disable Scent Debug")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.disablescentdebug.json", defaultValue = true)
    @Order(3)
    public boolean disableScentDebug = true;

    @Config.Comment("All crafting ingredient parasite drops stack to 16 except for strange bones. This makes them also stack to 16. Reintroduced after moving it to RLMixins")
    @Config.Name("Make Strange Bones stack to 16")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.strangebonestacking.json", defaultValue = true)
    @Order(4)
    public boolean strangeBoneStacking = true;

    @Config.Comment("SRP Commands don't have proper autocompletion. This fixes it. Also fixes the /help command for them.")
    @Config.Name("Fix SRP Command Autocompletion")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.commandfix.json", defaultValue = true)
    @Order(5)
    public boolean fixCommandOverrides = true;

    @Config.Comment({
            "Host and Herd summon their rupters/manglers only while dug down, also randomly without a target, and can send shockwaves and do swipe attacks in any state.",
            "This makes them only summon while emerged and having a target, only swipe while emerged and only send shockwaves while dug down."
    })
    @Config.Name("Fix Host/Herd Emerged Attacks")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.hostemergedattacks.json", defaultValue = true)
    @Order(6)
    public boolean fixHostEmergedAttacks = true;

    @Config.Comment("Tozoons, Hosts and Herds still take damage without an attacker (fire, poison, lava, cactus etc) while tunneled. This makes them immune to everything except void damage and /kill while fully tunneled.")
    @Config.Name("Fix Tunneled Parasite Immunity")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.tunneledimmunity.json", defaultValue = true)
    @Order(7)
    public boolean fixTunneledImmunity = true;

    @Config.Comment("Parasite projectiles (spineballs etc) and Ancient Pods freeze and accumulate in lazy chunks (loaded but not ticking), since they only despawn while ticking. This removes them when they end up in a lazy chunk.")
    @Config.Name("Remove Projectiles in Lazy Chunks")
    @Config.RequiresMcRestart
    @Order(8)
    public boolean removeLazyChunkProjectiles = true;

    @Config.Comment("When a parasite spots a target, One Mind alerts nearby parasites, which alert their neighbours and so on. If another mod stops a parasite from targeting (e.g. through potion effects or trinkets), that parasite gets alerted again and again, causing large lag spikes in big groups. This stops the chain at such parasites.")
    @Config.Name("Fix One Mind Lag Spikes")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.onemindchainfix.json", defaultValue = true)
    @Order(9)
    public boolean fixOneMindChain = true;
}
