package srpmixins.config.folders.tweaks;

import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.config.folders.TweaksConfig;
import srpmixins.util.SRPVersions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InfestationTweaks {
    public static final String NAME = "Infestation and Deterrents";
    public static final String DIR = TweaksConfig.DIR + "." + NAME;

    @Config.Comment({
            "Fully overhauls the beckon infestation spread logic to make it more performant. If there are other mods that use mixins with the infestation system, there will be incompatibilities.",
            "Not used with SRP 1.10+, which has its own rewrite of the infestation logic.",
            "Incompatible with Cotesia Glomerata"
    })
    @Config.Name(INFESTATION_PERFORMANCE_OVERHAUL)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(0)
    public boolean infestationOverhaul = true;
    public static final String INFESTATION_PERFORMANCE_OVERHAUL = "Infestation Performance Overhaul";

    @Config.Comment("Beckons infest blocks in a square shaped area. This makes the area circular instead, looks better.")
    @Config.Name(CIRCULAR_INFESTATION_AREA)
    @Order(1)
    public boolean infestationAreaIsCircular = true;
    public static final String CIRCULAR_INFESTATION_AREA = "Circular Infestation Area";

    @Config.Comment("If set to true, fully disables the infestation reversion mechanic where killing a Beckon above certain infested blocks with low enough internal \"stage\" they will turn back to various non-infested blocks.")
    @Config.Name(DISABLE_INFESTATION_REVERSION)
    @Config.RequiresMcRestart
    @Order(2)
    public boolean infestationReversionToggle = false;
    public static final String DISABLE_INFESTATION_REVERSION = "Disable Infestation Reversion";

    @Config.Comment("Will allow quenches to turn remain blocks to air on impact.")
    @Config.Name(QUENCHS_REMOVE_REMAINS)
    @Config.RequiresMcRestart
    @Order(3)
    public boolean quenchRemovesRemains = true;
    public static final String QUENCHS_REMOVE_REMAINS = "Quenchs Remove Remains";

    @Config.Comment({
            "Beckons spawned when there is infested blocks with no beckons around are normally able to despawn.",
            "Set to true to make those beckons persistent just like other beckons are."
    })
    @Config.Name(STOP_INFESTED_BLOCK_BECKON_DESPAWN)
    @Order(4)
    public boolean stopRemainBeckonDespawn = false;
    public static final String STOP_INFESTED_BLOCK_BECKON_DESPAWN = "Stop Infested Block Beckon Despawn";

    @Config.Comment("Deny Stage 3 Beckons growing up if a Stage 4 Beckon is already nearby (20 blocks distance)")
    @Config.Name(LIMIT_STAGE_4_BECKONS)
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(5)
    public boolean limitStage4Beckons = true;
    public static final String LIMIT_STAGE_4_BECKONS = "Limit Stage 4 Beckons";

    @Config.Comment("Whitelist Deterrent and Nexus mobs to take dmg per second if world is in low evolution phase")
    @Config.Name("Deterrents take damage from low phase whitelist")
    @Order(6)
    public List<String> whiteListedDeterrents = new ArrayList<>(Arrays.asList(
            "srparasites:kyphosis",
            "srparasites:sentry",
            "srparasites:seizer",
            "srparasites:dispatcherten",
            "srparasites:beckon_si",
            "srparasites:beckon_sii",
            "srparasites:beckon_siii",
            "srparasites:beckon_siv",
            "srparasites:dispatcher_si",
            "srparasites:dispatcher_sii",
            "srparasites:dispatcher_siii",
            "srparasites:dispatcher_siv"
    ));

    @Config.Comment("Set to true to use Deterrent taking dmg whitelist as blacklist")
    @Config.Name("Deterrent whitelist is blacklist")
    @Order(7)
    public boolean blackListDeterrents = false;

    @Config.Comment("Beckon infested area grows a lot of infested grass in it. Increase this multiplier to make it more rare (default SRP is 1, default here is 8x rarer).")
    @Config.Name("Infested Grass Rarity")
    @Config.RangeDouble(min = 0F)
    @Order(8)
    public float infestedGrassSpawnRateMultiplier = 8F;

    @Config.Comment("Play respective sounds when Beckons or Dispatchers of higher stages naturally spawn")
    @Config.Name("Play high stage Beckon+Dispatcher spawn sounds")
    @Config.RequiresMcRestart
    @SRPVersions(until = "1.10.0")
    @Order(9)
    public boolean playsounds = true;
}
