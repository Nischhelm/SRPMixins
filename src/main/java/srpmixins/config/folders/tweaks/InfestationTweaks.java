package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.SRPMixinsConfigHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class InfestationTweaks {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.deterrentlowphasedmg.json"); //ability for empty whitelist doesn't allow disabling
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.infestedgrassrarity.json");
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.circularinfestationarea.json", () -> !SRPMixinsConfigHandler.tweaks.infestation.infestationOverhaul && SRPMixinsConfigHandler.tweaks.infestation.infestationAreaIsCircular);
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.stopinfestedbeckondespawn.json", () -> !SRPMixinsConfigHandler.tweaks.infestation.infestationOverhaul && SRPMixinsConfigHandler.tweaks.infestation.stopRemainBeckonDespawn);
    }

    @Config.Comment({
            "Fully overhauls the beckon infestation spread logic to make it more performant. If there are other mods that use mixins with the infestation system, there will be incompatibilities.",
            "Incompatible with Cotesia Glomerata"
    })
    @Config.Name("Infestation Performance Overhaul")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.infestationoverhaul.json", defaultValue = true)
    @MixinConfig.CompatHandling(modid = "srpcotesia", desired = false, reason = "Disable \"Infestation Performance Overhaul\"!", warnIngame = false)
    @Order(0)
    public boolean infestationOverhaul = true;

    @Config.Comment("Beckons infest blocks in a square shaped area. This makes the area circular instead, looks better.")
    @Config.Name("Circular Infestation Area")
    @Order(1)
    public boolean infestationAreaIsCircular = true;

    @Config.Comment("If set to true, fully disables the infestation reversion mechanic where killing a Beckon above certain infested blocks with low enough internal \"stage\" they will turn back to various non-infested blocks.")
    @Config.Name("Disable Infestation Reversion")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.infestationreversiontoggle.json", defaultValue = false)
    @Order(2)
    public boolean infestationReversionToggle = false;

    @Config.Comment("Will allow quenches to turn remain blocks to air on impact.")
    @Config.Name("Quenchs Remove Remains")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.quenchremovesremains.json", defaultValue = true)
    @Order(3)
    public boolean quenchRemovesRemains = true;

    @Config.Comment({
            "Beckons spawned when there is infested blocks with no beckons around are normally able to despawn.",
            "Set to true to make those beckons persistent just like other beckons are."
    })
    @Config.Name("Stop Infested Block Beckon Despawn")
    @Order(4)
    public boolean stopRemainBeckonDespawn = false;

    @Config.Comment("Deny Stage 3 Beckons growing up if a Stage 4 Beckon is already nearby (20 blocks distance)")
    @Config.Name("Limit Stage 4 Beckons")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.beckonupgradedeny.json", defaultValue = true)
    @Order(5)
    public boolean limitStage4Beckons = true;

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
    @Order(9)
    public boolean playsounds = true;
}
