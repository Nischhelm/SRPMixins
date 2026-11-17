package srpmixins.config.folders.tweaks;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.config.ConfigHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class PhasePointsConfig {
    static {
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.minmaxphasedays.json", () -> !ConfigHandler.tweaks.phases.points.minMaxDaysPerPhase.isEmpty());
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.adapteddespawnlock.json", () -> ConfigHandler.tweaks.phases.points.adaptedDespawnPenaltyPhase > -1);
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.infestationpenalty.json", () -> !ConfigHandler.tweaks.infestation.infestationOverhaul && ConfigHandler.tweaks.phases.points.infestationPenaltyPhase > -1);
        FermiumRegistryAPI.enqueueMixin(false, "mixins.srpmixins.srp.biomespreadpenalty.json", () -> !ConfigHandler.fixes.parabiome.biomeSpreadOverhaul && ConfigHandler.tweaks.phases.points.biomeSpreadingPenaltyPhase > -1);
    }

    @Config.Comment("Bloody Clock also displays progress to next phase in percent")
    @Config.Name("Bloody Clock percentage")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.modifiedclock.json", defaultValue = true)
    @Order(0)
    public boolean modifyBloodyClock = true;

    @Config.Comment("If Bloody Clock percentage is true, also show point cooldown when using the clock")
    @Config.Name("Bloody Clock shows cooldown")
    @Order(1)
    public boolean bloodyClockShowsCooldown = true;

    @Config.Comment("Only give one penalty of evolution phase points when players sleep instead of a penalty per sleeping player (if player phases off)")
    @Config.Name("Flat sleep point penalty")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.flatsleeppenalty.json", defaultValue = true)
    @Order(2)
    public boolean flatSleepPenalty = true;

    @Config.Comment("Players can only get point penalty from adapted mobs despawning from this phase onwards (disable with -1, needs MC restart for full disable)")
    @Config.Name("Adapted Despawn Penalty First Phase")
    @Order(3)
    public int adaptedDespawnPenaltyPhase = 4;

    @Config.Comment("Players can only get point penalty from parasitic biome spreading from this phase on (disable with -1, needs MC restart for full disable)")
    @Config.Name("Biome Spreading Penalty First Phase")
    @Order(4)
    public byte biomeSpreadingPenaltyPhase = 5;

    @Config.Comment("Players can only get point penalty from beckon infestation spreading from this phase on (disable with -1, needs MC restart for full disable)")
    @Config.Name("Infestation Penalty First Phase")
    @Order(5)
    public byte infestationPenaltyPhase = 4;

    @Config.Comment("Allows using the parasite name inside the unlocking message (default: \"...\"), so it can for example be \"Unlocked Assimilated Enderdragon\".\n" +
            "Use the usual printf flags for it, so %s or %1$s.\n" +
            "This also automatically allows using a lang key instead. Add the %s flag inside the lang key translation then.")
    @Config.Name("Allow Parasite Name in Unlock Message")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.unlockmessagewithname.json", defaultValue = true)
    @Order(6)
    public boolean unlockWithParaName = true;

    @Config.Comment("Define custom parasite unlock messages here. These will only be used if the specified parasite is unlocked\n" +
            "Requires \"Allow Parasite Name in Unlock Message\"")
    @Config.Name("Custom Unlock Messages")
    @Order(7)
    public LinkedHashMap<String, String> customUnlockMessages = new LinkedHashMap<String, String>() {{
            put("sim_dragone","You hear distant wings flapping... A great beast has awoken");
    }};

    @Config.Comment("SRP has an option for parasites to stop dropping XP from a certain phase onwards. \n" +
            "To make this option a bit less intrusive, this list can be used to slowly decrease (or increase) the amount of xp dropped.\n" +
            "Starts with phase 0, can be used beyond phase 10 if \"More Phases\" is enabled.\n" +
            "Leave this list empty to fully disable the handler.\n" +
            "WARNING: This does not disable the original SRP option, so if that is enabled and phase is high enough, parasites will drop 0 xp no matter what")
    @Config.Name("XP Phase Multipliers")
    @Order(8)
    public float[] xpMultis = {
            1,
            1,
            1,
            1,
            1,
            1,
            1,
            1,
            1,
            1,
            1
    };

    @Config.Comment("SRP gives parasites potion effects depending on how many nodes and/or colonies exist in the world. \n" +
            "This tweak only applies those bonuses if the current phase is equal or higher than the phase from which on nodes or colonies are allowed.\n" +
            "Intended for custom phases where otherwise players/chunks with low phase would still experience stronger parasites from nodes/colonies at other spots in the world.")
    @Config.Name("Phaselocked Node/Colony Bonuses")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.customphasemechanics_nodecolonyphaselock.json", defaultValue = false)
    @Order(9)
    public boolean nodeColonyPhaseLock = false;

    @Config.Comment("Define how many ingame days each phase is allowed to take. Can be varied per dimension.\n" +
            "Setting a minimum means a phase will take at least that amount of ingame days.\n" +
            "Setting a maximum means the phase will automatically increase once the set amount of days has elapsed.\n" +
            "Setting both to the same value will fully ignore the point system and just increase the phase after the set amount of days.\n" +
            "Pattern: [dim = xxx] [phase =<> xxx] [min = xxx] [max = xxx] in any order with all of them optional\n" +
            "With phases being allowed to use operations =, !=, >, <, >=, <=\n" +
            "To set a range of phases, you can also write the phase twice, ie [phase >= 5] [phase <= 7] for phases 5 to 7\n" +
            "Setting no dimension or no phase will make it work for all of them respectively.\n" +
            "If more than one rule should apply, the one with the smallest min / biggest max value will take effect.\n" +
            "NOTE: similar to phase cooldowns this also counts the time that is slept away, not just actually played time.\n" +
            "Another NOTE: If playing with player phases or chunk phases, the mob cap is averaged over all players or chunks. Can't do player/chunk specific mob caps since mc 1.12.2 doesn't have local mob caps.")
    @Config.Name("Min/Max Days per Phase/Dimension")
    @Order(10)
    public List<String> minMaxDaysPerPhase = new ArrayList<>();

    @Config.Comment("Only give the sleep point penalty when the night actually got skipped, not when players leave the bed manually (fixes spamming in and out of bed)")
    @Config.Name("Fix sleep spam penalty")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.srpmixins.srp.sleepspamfix.json", defaultValue = true)
    @Order(11)
    public boolean sleepSpamFix = true;
}
