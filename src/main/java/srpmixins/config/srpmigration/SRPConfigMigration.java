package srpmixins.config.srpmigration;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import srpmixins.Tags;

/**
 * Migrates the SRP config files of older SRP versions (1.9.6 and newer) to the installed SRP version.
 * <p>
 * Properties that still have the default value of the version the file is from get removed, so SRP writes its current
 * default. Renamed properties get moved. The files get the SRP version as config version, files without one get their
 * version guessed from their properties.
 */
public final class SRPConfigMigration {

    private static final String MAIN = "SRParasites.cfg";
    private static final String SYSTEMS = "SRParasitesSystems.cfg";
    private static final String WORLD = "SRParasitesWorld.cfg";

    private static final String PROPERTIES = "parasite_properties";
    private static final String TOOLS = "tools";
    private static final String PHASES = "parasite_evolution_phases";
    private static final String BIOME = "world_biome";
    private static final String SHROUDED_BIOME = "world_biome_01";
    private static final String VECTOR = "world_emerging_infestation_vector";
    private static final String GENERAL_WORLD = "configuration_world";
    private static final String DISLODGEMENTS = "parasite_dislodgment";
    private static final String OLD_TORNADOES = "Enable Venkrol tornadoes";
    private static final String NEW_TORNADOES = "Enable Beckon tornadoes";
    /** Default lure block cooldowns of phase 1 - 8, the same in all SRP versions */
    private static final int[] LURE_COOLDOWNS = {10, 20, 50, 250, 300, 600, 600, 1200};
    /** Dislodgement names by id */
    private static final String[] DISLODGEMENT_NAMES = {
            "COTH_IGNORE_AMP", "COTH_TIERS", "SUMMON_BY_DEATH", "POTION_EFFECTS", "STATS", "DEATH_RAID", "ITEM_DURABILITY",
            "HEALING_DEATH", "DAMAGE_DEATH", "FOOD_DEATH", "DEATH_HIGH_VERSIONS", "PARASITE_NO_POTION", "HEALTH_DRAINING",
            "FOOD_DRAINING", "NEXT_PHASE", "GROWL_NOISE", "WALK_NOISE", "SHIELD_FOOD", "LOOT_XP_CANCEL", "KILLCOUNT_INCREASE",
            "GIVE_BODIES", "BURNING_DEATH", "SAME_VERSION_DYING", "COLONY_NO_LIMIT", "NEXUS_GROWTH", "PARASITE_BLOCK"
    };
    /** Dislodgement trigger names by id, 6 - 9 don't exist */
    private static final String[] TRIGGER_NAMES = {
            "RIGHT_CLICK_BLOCK", "XP_PICKUP", "ITEM_PICKUP", "HEALING", "USE_ITEM", "MENU_CLOSE", null, null, null, null,
            "PARASITE_DEATH", "PARASITE_BLOCK_BREAK", "NEXUS_I_DEATH", "NEXUS_II_DEATH", "NEXUS_III_DEATH", "NEXUS_IV_DEATH",
            "PURIFIER", "NODE_CORE_BREAK", "COLONY_CORE_BREAK"
    };

    /**
     * The migration steps, oldest first. Each one runs on files older than its version, if the installed SRP version
     * is at least its version.
     */
    private enum Step {
        TO_1_9_12("1.9.12", MAIN, SRPConfigMigration::splitDamageLists),
        TO_1_9_16("1.9.16", SYSTEMS, SRPConfigMigration::moveLureValues),
        TO_1_9_17("1.9.17", SYSTEMS, SRPConfigMigration::fixFeralIds),
        TO_1_9_19("1.9.19", SYSTEMS, SRPConfigMigration::raiseDisabledPhases),
        TO_1_10_0_MAIN("1.10.0", MAIN, SRPConfigMigration::renameMobCaps),
        TO_1_10_0_REGEN("1.10.0", MAIN, SRPConfigMigration::convertRegen),
        TO_1_10_0_WORLD("1.10.0", WORLD, SRPConfigMigration::moveShroudedBiome),
        TO_1_10_8("1.10.8", WORLD, SRPConfigMigration::fixVectorHealthTypo),
        TO_1_10_10("1.10.10", WORLD, SRPConfigMigration::renameTornadoes),
        /** SRP doesn't fix the ids in existing lists, so files written by newer versions can still have them */
        TO_1_10_10_FERAL("1.10.10", SYSTEMS, SRPConfigMigration::fixFeralIds),
        TO_1_10_11("1.10.11", SYSTEMS, SRPConfigMigration::nameDislodgements);

        private final ArtifactVersion version;
        private final String fileName;
        private final Consumer<Configuration> migration;

        Step(String version, String fileName, Consumer<Configuration> migration) {
            this.version = new DefaultArtifactVersion(version);
            this.fileName = fileName;
            this.migration = migration;
        }
    }

    /** Detected version range per config directory, from before the first file in it got migrated */
    private static final Map<File, int[]> DETECTED_VERSIONS = new HashMap<>();
    /** {@link #findUnmigratedVersion} per config directory, from before the first file in it got migrated */
    private static final Map<File, Optional<String>> UNMIGRATED_VERSIONS = new HashMap<>();
    private static final List<Configuration> MIGRATED = new ArrayList<>();

    private SRPConfigMigration() {
    }

    public static String getInstalledSRPVersion() {
        return Loader.instance().getIndexedModList().get("srparasites").getVersion();
    }

    /**
     * Loads the SRP config file, migrated to the given SRP version. Migrated files get written right away, so SRP
     * loading the file again reads the migrated version.
     * <p>
     * With an SRP version newer than all known ones, files only get migrated to and stamped with the newest known
     * version, so they still get migrated once the installed version is known.
     */
    public static Configuration loadAndMigrate(File file, String installedVersion) {
        ArtifactVersion newestKnown = SRPConfigHistory.get().getNewestVersion();
        String version = newestKnown.compareTo(new DefaultArtifactVersion(installedVersion)) < 0 ? newestKnown.toString() : installedVersion;
        ArtifactVersion srpVersion = new DefaultArtifactVersion(version);

        Optional<String> unmigrated = UNMIGRATED_VERSIONS.computeIfAbsent(file.getAbsoluteFile().getParentFile(), SRPConfigMigration::findUnmigratedVersion);
        Configuration config = ConfigMigrator.loadAndMigrate(file, version, (cfg, fileVersion) -> {
            if (!unmigrated.isPresent()) migrate(cfg, file, fileVersion, srpVersion);
        });
        if (unmigrated.isPresent()) migrate(config, file, new DefaultArtifactVersion(unmigrated.get()), srpVersion);
        if (config.hasChanged()) {
            config.save();
            MIGRATED.add(config);
        }
        return config;
    }

    /**
     * Saves the migrated files again after SRP read them, because Forge doesn't read comments from the file, so
     * they are only complete once SRP set them.
     */
    public static void saveMigrated() {
        MIGRATED.forEach(Configuration::save);
        MIGRATED.clear();
    }

    private static void migrate(Configuration config, File file, @Nullable ArtifactVersion fileVersion, ArtifactVersion srpVersion) {
        SRPConfigHistory history = SRPConfigHistory.get();
        int[] range;
        if (fileVersion != null) {
            int index = Math.max(0, history.floorIndex(fileVersion));
            range = new int[]{index, index};
        } else {
            range = DETECTED_VERSIONS.computeIfAbsent(file.getAbsoluteFile().getParentFile(), dir -> detectVersion(dir, history));
        }
        ArtifactVersion oldest = history.versions.get(range[0]);
        if (oldest.compareTo(srpVersion) >= 0) return;

        Tags.LOGGER.info("Migrating SRP config {} from SRP {} to {}", file.getName(), fileVersion != null ? fileVersion : "version " + oldest + " - " + history.versions.get(range[1]), srpVersion);
        int newest = Math.min(range[1], history.floorIndex(srpVersion));
        history.removeDefaultValues(config, file.getName(), range[0], newest);
        for (Step step : Step.values()) {
            if (step.fileName.equals(file.getName()) && oldest.compareTo(step.version) < 0 && step.version.compareTo(srpVersion) <= 0) {
                step.migration.accept(config);
            }
        }
    }

    /**
     * SRPMixins 3.0.3 and older stamped configs with the installed SRP version without migrating them, if they didn't
     * know that version. Those still have options that don't exist in configs created by the version they are stamped as.
     *
     * @return the newest version the configs can really be from, empty if they are stamped correctly
     */
    private static Optional<String> findUnmigratedVersion(File dir) {
        if (isStampedWithOldOption(new File(dir, WORLD), "1.10.10", GENERAL_WORLD, OLD_TORNADOES)) return Optional.of("1.10.9");
        if (isStampedWithOldOption(new File(dir, SYSTEMS), "1.10.11", PHASES + "_1", "Phase 1 Dislodgment")) return Optional.of("1.10.10");
        return Optional.empty();
    }

    /** Whether the file is stamped as the version that removed the option or newer, but still has it */
    private static boolean isStampedWithOldOption(File file, String removedIn, String category, String name) {
        if (!file.isFile() || file.length() == 0) return false;
        Configuration config = new Configuration(file);
        String version = config.getLoadedConfigVersion();
        return version != null && !ConfigMigrator.isOlderThan(new DefaultArtifactVersion(version), removedIn) && config.hasKey(category, name);
    }

    private static int[] detectVersion(File dir, SRPConfigHistory history) {
        Map<String, Configuration> configs = new HashMap<>();
        for (String name : SRPConfigHistory.FILES) {
            File file = new File(dir, name);
            if (file.isFile() && file.length() > 0) configs.put(name, new Configuration(file));
        }
        return history.detectVersion(configs);
    }

    // ------------------------------------------------------------------------------------------------
    // Steps
    // ------------------------------------------------------------------------------------------------

    /** The damage type lists got split by damage source, the old ones held damage types like the new "Else" ones */
    private static void splitDamageLists(Configuration config) {
        move(config, PROPERTIES, "Damage Cap BlackList", PROPERTIES, "Damage Cap BlackList Else");
        move(config, PROPERTIES, "Damage Types BlackList", PROPERTIES, "Damage Types BlackList Else");
        move(config, PROPERTIES, "Mobs Additional Weakness", PROPERTIES, "Damage Additional Weakness Else");
        move(config, TOOLS, "Armor Damage Types BlackList", TOOLS, "Armor Damage Types BlackList Else");
    }

    /**
     * The points lost by using a carcass were set by "Lure Value" until 1.9.12, and by "Lure Block Cooldown Value" in
     * 1.9.13 - 1.9.15, where "Carcass Value" was the cooldown. Lure block cooldowns get their default.
     */
    private static void moveLureValues(Configuration config) {
        for (int phase = 1; phase <= LURE_COOLDOWNS.length; phase++) {
            String category = PHASES + "_" + phase;
            String carcass = "Phase " + phase + " Carcass Value";
            String cooldown = "Phase " + phase + " Lure Block Cooldown Value";
            Property lure = ConfigMigrator.getProperty(config, category, cooldown);
            if (lure == null) {
                move(config, category, "Phase " + phase + " Lure Value", category, carcass);
                continue;
            }
            config.getCategory(category).remove(carcass);
            int defaultCooldown = LURE_COOLDOWNS[phase - 1];
            if (lure.getInt(defaultCooldown) != defaultCooldown) move(config, category, cooldown, category, carcass);
        }
    }

    /** The feral parasites are called fer_*, the default spawn lists of 1.9.13 - 1.9.16 had them as feral_* */
    private static void fixFeralIds(Configuration config) {
        for (int phase = -1; phase <= 10; phase++) {
            Property list = ConfigMigrator.getProperty(config, PHASES + "_" + phase, "Phase " + phase + " Spawn Entity List");
            if (list == null || !list.isList()) continue;
            String[] entries = list.getStringList();
            String[] fixed = Arrays.stream(entries).map(entry -> entry.replace("srparasites:feral_", "srparasites:fer_")).toArray(String[]::new);
            if (!Arrays.equals(entries, fixed)) list.set(fixed);
        }
    }

    /** Phase 9 was above the last phase, so it disabled the feature. With phase 9 and 10 existing that's phase 11 */
    private static void raiseDisabledPhases(Configuration config) {
        for (String name : new String[]{"Assimilation Stop Hiding", "Beckon Summoning Cooldown", "Collective Consciousness", "Colony Unlock", "Feral COTH", "Fishing Denied", "Loot Denied", "Node Unlock", "Parasites Ignore Sunlight", "Rupter Stop Hiding", "Sleep Point Multiplier", "Total Slaughter"}) {
            Property phase = ConfigMigrator.getProperty(config, PHASES, "Phase " + name);
            if (phase != null && phase.getInt(0) == 9) phase.set(11);
        }
    }

    /** Parasites heal once per second instead of every tick */
    private static void convertRegen(Configuration config) {
        for (String type : new String[]{"Adapted", "Ancient", "Deterrent", "Preeminent", "Primitive", "Pure"}) {
            Property regen = ConfigMigrator.getProperty(config, PROPERTIES + "_" + type.toLowerCase(Locale.ROOT), "Version " + type + " Regen");
            if (regen == null || !regen.isDoubleValue()) continue;
            regen.set(Math.min(1024.0, Math.round(regen.getDouble() * 20 * 10000) / 10000.0));
        }
    }

    private static void renameMobCaps(Configuration config) {
        move(config, PROPERTIES, "Mob Cap", PROPERTIES, "Mob Cap Total");
        move(config, PROPERTIES, "Gnat Cap", PROPERTIES, "Mob Gnat Cap");
    }

    /** The parasite biome settings moved into the category of the Shrouded biome */
    private static void moveShroudedBiome(Configuration config) {
        for (String name : new String[]{"Color Foliage", "Color Grass", "Color Sky", "Color Water", "Fog Color Red Value", "Fog Color Green Value", "Fog Color Blue Value", "Heal Penalty", "Spawn Entity List", "Weight"}) {
            move(config, BIOME, "Biome " + name, SHROUDED_BIOME, "Biome Shrouded " + name);
        }
    }

    private static void fixVectorHealthTypo(Configuration config) {
        move(config, VECTOR, "EIV Default Heatlh", VECTOR, "EIV Default Health");
        move(config, VECTOR, "EIV Heatlh Cap", VECTOR, "EIV Health Cap");
    }

    /** Wrongly stamped files have both options, there disabled tornadoes stay disabled */
    private static void renameTornadoes(Configuration config) {
        Property oldProperty = ConfigMigrator.getProperty(config, GENERAL_WORLD, OLD_TORNADOES);
        if (oldProperty == null) return;
        Property newProperty = ConfigMigrator.getProperty(config, GENERAL_WORLD, NEW_TORNADOES);
        if (newProperty == null) {
            ConfigMigrator.moveProperty(config, GENERAL_WORLD, OLD_TORNADOES, GENERAL_WORLD, NEW_TORNADOES);
            return;
        }
        if (!oldProperty.getBoolean(true)) newProperty.set(false);
        config.getCategory(GENERAL_WORLD).remove(OLD_TORNADOES);
    }

    /** Dislodgements and their triggers are listed by name instead of id, the triggers in the category of their dislodgement */
    private static void nameDislodgements(Configuration config) {
        for (int phase = 1; phase <= 10; phase++) {
            String category = PHASES + "_" + phase;
            nameIds(config, category, "Phase " + phase + " Dislodgment", category, "Phase " + phase + " Dislodgements", DISLODGEMENT_NAMES);
        }
        for (int id = 0; id < DISLODGEMENT_NAMES.length; id++) {
            String paddedId = String.format(Locale.ROOT, "%03d", id);
            nameIds(config, DISLODGEMENTS, "Dislo " + paddedId + " Trigger List", DISLODGEMENTS + "_" + paddedId, "Dislo " + id + " Triggers", TRIGGER_NAMES);
        }
    }

    /**
     * SRP 1.10.11 might already have created the new list while the file wasn't migrated yet, so a new list with the
     * default values gets replaced.
     */
    private static void nameIds(Configuration config, String oldCategory, String oldName, String newCategory, String newName, String[] names) {
        Property ids = ConfigMigrator.removeProperty(config, oldCategory, oldName);
        if (ids == null || !ids.isList()) return;
        Property existing = ConfigMigrator.getProperty(config, newCategory, newName);
        if (existing != null) {
            String[] defaultIds = SRPConfigHistory.get().getDefaultList(SYSTEMS, oldCategory, oldName, "1.10.10");
            if (defaultIds == null || !Arrays.equals(existing.getStringList(), toNames(defaultIds, names))) return;
        }
        config.getCategory(newCategory).put(newName, new Property(newName, toNames(ids.getStringList(), names), Property.Type.STRING));
    }

    /** Skips unknown ids, all ids together become ALL */
    private static String[] toNames(String[] ids, String[] names) {
        Set<String> result = new LinkedHashSet<>();
        for (String entry : ids) {
            try {
                int id = Integer.parseInt(entry.trim());
                if (id >= 0 && id < names.length && names[id] != null) result.add(names[id]);
            } catch (NumberFormatException e) {
                Tags.LOGGER.warn("Skipping invalid dislodgement id {} while migrating the SRP config", entry);
            }
        }
        if (result.size() == Arrays.stream(names).filter(Objects::nonNull).count()) return new String[]{"ALL"};
        return result.toArray(new String[0]);
    }

    /**
     * Moves the property unless the destination already exists. The version of files without a config version is only
     * guessed, so the step might have been done already.
     */
    private static void move(Configuration config, String srcCategory, String srcName, String dstCategory, String dstName) {
        if (!config.hasKey(dstCategory, dstName)) {
            ConfigMigrator.moveProperty(config, srcCategory, srcName, dstCategory, dstName);
        }
    }
}
