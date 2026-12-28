package srpmixins.config.folders.fixes;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.FixesConfig;
import srpmixins.util.SRPVersions;

public class VariousFixes {
    public static final String NAME = "Various";
    public static final String DIR = FixesConfig.DIR + "." + NAME;

    @Config.Comment("Some parasites have broken right click handling. When looking at them, all right click actions such as raising shields and drinking potions will get cancelled. This fixes it.")
    @Config.Name(FIX_RIGHT_CLICKING_PARASITE_ENTITIES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.10")
    @Order(0)
    public boolean fixParasiteMobRightClick = true;
    public static final String FIX_RIGHT_CLICKING_PARASITE_ENTITIES = "Fix Right Clicking Parasite Entities";

    @Config.Comment("Fixes Parasites with Tendrils regaining them on chunk reload. Also fixes Assimilated Enderdragon regaining its head the same way.")
    @Config.Name(FIX_PARAS_REGAINING_TENDRILS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(1)
    public boolean fixTendrilRegain = true;
    public static final String FIX_PARAS_REGAINING_TENDRILS = "Fix Paras Regaining Tendrils";

    @Config.Comment("Parasites can't break blocks with zero hardness (slime, tnt etc). This fixes it.")
    @Config.Name(FIX_ZERO_HARDNESS_BREAK)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(2)
    public boolean fixZeroHardness = true;
    public static final String FIX_ZERO_HARDNESS_BREAK = "Fix Zero Hardness Break";

    @Config.Comment("Disables the automatic debug log spam for Scent Entities")
    @Config.Name(DISABLE_SCENT_DEBUG)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(3)
    public boolean disableScentDebug = true;
    public static final String DISABLE_SCENT_DEBUG = "Disable Scent Debug";

    @Config.Comment("All crafting ingredient parasite drops stack to 16 except for strange bones. This makes them also stack to 16. Reintroduced after moving it to RLMixins")
    @Config.Name(MAKE_STRANGE_BONES_STACK_TO_16)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(4)
    public boolean strangeBoneStacking = true;
    public static final String MAKE_STRANGE_BONES_STACK_TO_16 = "Make Strange Bones stack to 16";

    @Config.Comment("SRP Commands don't have proper autocompletion. This fixes it. Also fixes the /help command for them.")
    @Config.Name(FIX_SRP_COMMAND_AUTOCOMPLETION)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(5)
    public boolean fixCommandOverrides = true;
    public static final String FIX_SRP_COMMAND_AUTOCOMPLETION = "Fix SRP Command Autocompletion";

    @Config.Comment({
            "Host and Herd summon their rupters/manglers only while dug down, also randomly without a target, and can send shockwaves and do swipe attacks in any state.",
            "This makes them only summon while emerged and having a target, only swipe while emerged and only send shockwaves while dug down."
    })
    @Config.Name(FIX_HOST_HERD_EMERGED_ATTACKS)
    @Config.RequiresMcRestart
    @Order(6)
    public boolean fixHostEmergedAttacks = true;
    public static final String FIX_HOST_HERD_EMERGED_ATTACKS = "Fix Host/Herd Emerged Attacks";

    @Config.Comment("Tozoons, Hosts and Herds still take damage without an attacker (fire, poison, lava, cactus etc) while tunneled. This makes them immune to everything except void damage and /kill while fully tunneled. Tozoons don't tunnel with SRP 1.10+.")
    @Config.Name(FIX_TUNNELED_PARASITE_IMMUNITY)
    @Config.RequiresMcRestart
    @Order(7)
    public boolean fixTunneledImmunity = true;
    public static final String FIX_TUNNELED_PARASITE_IMMUNITY = "Fix Tunneled Parasite Immunity";

    @Config.Comment("Parasite projectiles (spineballs etc) and Ancient Pods freeze and accumulate in lazy chunks (loaded but not ticking), since they only despawn while ticking. This removes them when they end up in a lazy chunk.")
    @Config.Name("Remove Projectiles in Lazy Chunks")
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(8)
    public boolean removeLazyChunkProjectiles = true;

    @Config.Comment("When a parasite spots a target, One Mind alerts nearby parasites, which alert their neighbours and so on. If another mod stops a parasite from targeting (e.g. through potion effects or trinkets), that parasite gets alerted again and again, causing large lag spikes in big groups. This stops the chain at such parasites.")
    @Config.Name(FIX_ONE_MIND_LAG_SPIKES)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(9)
    public boolean fixOneMindChain = true;
    public static final String FIX_ONE_MIND_LAG_SPIKES = "Fix One Mind Lag Spikes";
}
