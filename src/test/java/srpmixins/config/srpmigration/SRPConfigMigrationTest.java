package srpmixins.config.srpmigration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import org.junit.Assume;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SRPConfigMigrationTest {

    private static final File CONFIGS = new File("src/test/resources/srp-default-configs");
    private static final File HISTORY = new File("src/main/resources" + SRPConfigHistory.RESOURCE);
    private static final String SYSTEMS = "SRParasitesSystems.cfg";
    private static final String[] TARGETS = {"1.9.21", "1.10.9", "1.10.10", "1.10.11"};

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    /** The default configs are not in the repository, see the generateSrpConfigHistory gradle task */
    @BeforeClass
    public static void initForge() {
        SRPConfigHistoryGenerator.initForge();
    }

    @Before
    public void requireDefaultConfigs() {
        Assume.assumeTrue("No default SRP configs in " + CONFIGS, CONFIGS.isDirectory());
    }

    @Test
    public void historyIsUpToDate() throws IOException {
        String expected = SRPConfigHistoryGenerator.generate(CONFIGS);
        String actual = new String(Files.readAllBytes(HISTORY.toPath()), StandardCharsets.UTF_8);
        assertEquals("srp_config_history.json is outdated, run the generateSrpConfigHistory gradle task", expected, actual);
    }

    @Test
    public void detectsVersionOfDefaultConfigs() {
        SRPConfigHistory history = SRPConfigHistory.get();
        List<String> failures = new ArrayList<>();
        for (String version : SRPConfigHistoryGenerator.getVersions(CONFIGS)) {
            Map<String, Configuration> configs = new HashMap<>();
            for (String fileName : SRPConfigHistory.FILES) {
                configs.put(fileName, new Configuration(new File(new File(CONFIGS, version), fileName)));
            }
            int[] range = history.detectVersion(configs);
            DefaultArtifactVersion artifactVersion = new DefaultArtifactVersion(version);
            if (history.versions.get(range[0]).compareTo(artifactVersion) > 0 || history.versions.get(range[1]).compareTo(artifactVersion) < 0) {
                failures.add(version + " detected as " + history.versions.get(range[0]) + " - " + history.versions.get(range[1]));
            }
        }
        assertTrue(String.join("\n", failures), failures.isEmpty());
    }

    /** Untouched configs of every older version end up with only the defaults of the target version */
    @Test
    public void defaultConfigsGetNewDefaults() throws IOException {
        List<String> failures = new ArrayList<>();
        for (String target : TARGETS) {
            Map<String, Map<String, Property>> expected = readAll(new File(CONFIGS, target));
            for (String version : SRPConfigHistoryGenerator.getVersions(CONFIGS)) {
                if (new DefaultArtifactVersion(version).compareTo(new DefaultArtifactVersion(target)) > 0) continue;
                File dir = copy(version);
                migrateAll(dir, target);
                for (String fileName : SRPConfigHistory.FILES) {
                    Configuration migrated = new Configuration(new File(dir, fileName));
                    if (!target.equals(migrated.getLoadedConfigVersion())) {
                        failures.add(version + " -> " + target + ": " + fileName + " has config version " + migrated.getLoadedConfigVersion());
                    }
                    forEachProperty(migrated, (key, property) -> {
                        Property expectedProperty = expected.get(fileName).get(key);
                        if (expectedProperty == null) {
                            failures.add(version + " -> " + target + ": " + fileName + " " + key + " doesn't exist in " + target);
                        } else if (!sameValue(property, expectedProperty)) {
                            failures.add(version + " -> " + target + ": " + fileName + " " + key + " = " + value(property) + " instead of " + value(expectedProperty));
                        }
                    });
                }
            }
        }
        assertTrue(failures.size() + " failures:\n" + String.join("\n", failures), failures.isEmpty());
    }

    @Test
    public void renamedPropertiesKeepCustomValues() throws IOException {
        File dir = copy("1.9.11");
        set(dir, "SRParasites.cfg", "parasite_properties", "Damage Cap BlackList", new String[]{"inFire"});
        set(dir, "SRParasites.cfg", "parasite_properties", "Mob Cap", "55");
        set(dir, "SRParasitesWorld.cfg", "world_biome", "Biome Weight", "5");
        File dir2 = tmp.newFolder();
        for (File file : dir.listFiles()) Files.copy(file.toPath(), new File(dir2, file.getName()).toPath());

        migrateAll(dir, "1.10.9");
        assertArrayEquals(new String[]{"inFire"}, get(dir, "SRParasites.cfg", "parasite_properties", "Damage Cap BlackList Else").getStringList());
        assertEquals("55", get(dir, "SRParasites.cfg", "parasite_properties", "Mob Cap Total").getString());
        assertEquals("5", get(dir, "SRParasitesWorld.cfg", "world_biome_01", "Biome Shrouded Weight").getString());
        assertFalse(new Configuration(new File(dir, "SRParasites.cfg")).hasKey("parasite_properties", "Mob Cap"));

        // 1.10 steps don't run with SRP 1.9.21 installed
        migrateAll(dir2, "1.9.21");
        assertArrayEquals(new String[]{"inFire"}, get(dir2, "SRParasites.cfg", "parasite_properties", "Damage Cap BlackList Else").getStringList());
        assertEquals("55", get(dir2, "SRParasites.cfg", "parasite_properties", "Mob Cap").getString());
        assertEquals("5", get(dir2, "SRParasitesWorld.cfg", "world_biome", "Biome Weight").getString());
    }

    @Test
    public void vectorHealthTypoGetsFixed() throws IOException {
        File dir = copy("1.10.7");
        set(dir, "SRParasitesWorld.cfg", "world_emerging_infestation_vector", "EIV Default Heatlh", "999");
        migrateAll(dir, "1.10.9");
        assertEquals("999", get(dir, "SRParasitesWorld.cfg", "world_emerging_infestation_vector", "EIV Default Health").getString());
    }

    @Test
    public void disabledTornadoesStayDisabled() throws IOException {
        File dir = copy("1.10.9");
        set(dir, "SRParasitesWorld.cfg", "configuration_world", "Enable Venkrol tornadoes", "false");
        migrateAll(dir, "1.10.10");
        assertEquals("false", get(dir, "SRParasitesWorld.cfg", "configuration_world", "Enable Beckon tornadoes").getString());
        assertFalse(new Configuration(new File(dir, "SRParasitesWorld.cfg")).hasKey("configuration_world", "Enable Venkrol tornadoes"));
    }

    @Test
    public void lureValuesBecomeCarcassValues() throws IOException {
        File dir = copy("1.9.12");
        set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Lure Value", "1234");
        migrateAll(dir, "1.9.21");
        assertEquals("1234", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Carcass Value").getString());
        assertNull(get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Lure Value"));

        for (String version : new String[]{"1.9.13", "1.9.14", "1.9.15"}) {
            dir = copy(version);
            set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Lure Block Cooldown Value", "1234");
            set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Carcass Value", "77");
            set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_5", "Phase 5 Carcass Value", "88");
            migrateAll(dir, "1.9.21");
            assertEquals("1234", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Carcass Value").getString());
            // missing properties get their default from SRP
            assertNull(get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Lure Block Cooldown Value"));
            assertNull(get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_5", "Phase 5 Carcass Value"));
        }

        for (String version : new String[]{"1.9.16", "1.9.17", "1.9.18", "1.9.21"}) {
            dir = copy(version);
            set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Lure Block Cooldown Value", "1234");
            set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Carcass Value", "77");
            migrateAll(dir, "1.10.10");
            assertEquals("1234", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Lure Block Cooldown Value").getString());
            assertEquals("77", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_4", "Phase 4 Carcass Value").getString());
        }
    }

    @Test
    public void feralIdsGetFixed() throws IOException {
        String[][] runs = {{"1.9.14", "1.9.21"}, {"1.9.14", "1.10.10"}, {"1.9.21", "1.10.10"}, {"1.10.9", "1.10.10"}};
        for (String[] run : runs) {
            File dir = copy(run[0]);
            set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_5", "Phase 5 Spawn Entity List", new String[]{"srparasites:feral_cow;10;1;2", "srparasites:rupter;10;1;2"});
            migrateAll(dir, run[1]);
            assertArrayEquals(new String[]{"srparasites:fer_cow;10;1;2", "srparasites:rupter;10;1;2"}, get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_5", "Phase 5 Spawn Entity List").getStringList());
        }
    }

    @Test
    public void disabledPhasesStayDisabled() throws IOException {
        File dir = copy("1.9.18");
        set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases", "Phase Loot Denied", "9");
        set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases", "Phase Node Unlock", "8");
        migrateAll(dir, "1.9.21");
        assertEquals("11", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases", "Phase Loot Denied").getString());
        assertEquals("8", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases", "Phase Node Unlock").getString());

        dir = copy("1.9.19");
        set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases", "Phase Loot Denied", "9");
        migrateAll(dir, "1.10.10");
        assertEquals("9", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases", "Phase Loot Denied").getString());
    }

    @Test
    public void regenGetsConvertedToPerSecond() throws IOException {
        File dir = copy("1.9.21");
        set(dir, "SRParasites.cfg", "parasite_properties_adapted", "Version Adapted Regen", "0.15");
        set(dir, "SRParasites.cfg", "parasite_properties_pure", "Version Pure Regen", "0.0");
        set(dir, "SRParasites.cfg", "parasite_properties_ancient", "Version Ancient Regen", "100.0");
        migrateAll(dir, "1.10.10");
        assertEquals("3.0", get(dir, "SRParasites.cfg", "parasite_properties_adapted", "Version Adapted Regen").getString());
        assertEquals("0.0", get(dir, "SRParasites.cfg", "parasite_properties_pure", "Version Pure Regen").getString());
        assertEquals("1024.0", get(dir, "SRParasites.cfg", "parasite_properties_ancient", "Version Ancient Regen").getString());
    }

    /** SRP versions newer than the history don't get stamped, so their migration still runs once they are known */
    @Test
    public void unknownVersionsGetNewestKnownVersion() throws IOException {
        String newest = SRPConfigHistory.get().getNewestVersion().toString();
        File dir = copy("1.10.9");
        migrateAll(dir, "99.0");
        for (String fileName : SRPConfigHistory.FILES) {
            assertEquals(newest, new Configuration(new File(dir, fileName)).getLoadedConfigVersion());
        }
    }

    /** SRPMixins 3.0.3 and older stamped 1.10.0 - 1.10.9 configs as 1.10.10 without migrating them */
    @Test
    public void wronglyStampedConfigsGetRepaired() throws IOException {
        File dir = copyStamped("1.10.9", "1.10.10");
        set(dir, "SRParasitesWorld.cfg", "configuration_world", "Enable Venkrol tornadoes", "false");
        set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_3", "Phase 3 Dislodgment Cost", "7.0");
        Configuration world = new Configuration(new File(dir, "SRParasitesWorld.cfg"), "1.10.10");
        world.get("configuration_world", "Enable Beckon tornadoes", true);
        world.save();

        migrateAll(dir, "1.10.10");
        assertEquals("false", get(dir, "SRParasitesWorld.cfg", "configuration_world", "Enable Beckon tornadoes").getString());
        assertFalse(new Configuration(new File(dir, "SRParasitesWorld.cfg")).hasKey("configuration_world", "Enable Venkrol tornadoes"));
        assertEquals("7.0", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_3", "Phase 3 Dislodgment Cost").getString());
        // old defaults are removed, so SRP writes the new ones
        assertNull(get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_2", "Phase 2 Dislodgment Cost"));
        assertNull(get(dir, "SRParasitesSystems.cfg", "parasite_dislodgment_012", "Dislo 12 Point Cost"));
    }

    @Test
    public void correctlyStampedConfigsAreNotRepaired() throws IOException {
        File dir = copyStamped("1.10.10", "1.10.10");
        set(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_2", "Phase 2 Dislodgment Cost", "3.0");
        migrateAll(dir, "1.10.10");
        assertEquals("3.0", get(dir, "SRParasitesSystems.cfg", "parasite_evolution_phases_2", "Phase 2 Dislodgment Cost").getString());
    }

    @Test
    public void dislodgementIdsBecomeNames() throws IOException {
        for (String version : new String[]{"1.10.9", "1.10.10"}) {
            File dir = copy(version);
            set(dir, SYSTEMS, "parasite_evolution_phases_2", "Phase 2 Dislodgment", new String[]{"3", "0", "25", "99"});
            set(dir, SYSTEMS, "parasite_evolution_phases_3", "Phase 3 Dislodgment", new String[0]);
            set(dir, SYSTEMS, "parasite_dislodgment", "Dislo 001 Trigger List", new String[]{"0", "10", "18", "7"});
            set(dir, SYSTEMS, "parasite_dislodgment", "Dislo 004 Trigger List", new String[]{"0", "1", "2", "3", "4", "5", "10", "11", "12", "13", "14", "15", "16", "17", "18"});
            migrateAll(dir, "1.10.11");
            assertArrayEquals(new String[]{"POTION_EFFECTS", "COTH_IGNORE_AMP", "PARASITE_BLOCK"}, get(dir, SYSTEMS, "parasite_evolution_phases_2", "Phase 2 Dislodgements").getStringList());
            assertArrayEquals(new String[0], get(dir, SYSTEMS, "parasite_evolution_phases_3", "Phase 3 Dislodgements").getStringList());
            assertArrayEquals(new String[]{"RIGHT_CLICK_BLOCK", "PARASITE_DEATH", "COLONY_CORE_BREAK"}, get(dir, SYSTEMS, "parasite_dislodgment_001", "Dislo 1 Triggers").getStringList());
            assertArrayEquals(new String[]{"ALL"}, get(dir, SYSTEMS, "parasite_dislodgment_004", "Dislo 4 Triggers").getStringList());
            assertNull(get(dir, SYSTEMS, "parasite_evolution_phases_2", "Phase 2 Dislodgment"));
            assertNull(get(dir, SYSTEMS, "parasite_dislodgment", "Dislo 001 Trigger List"));
            // untouched lists get their default from SRP
            assertNull(get(dir, SYSTEMS, "parasite_evolution_phases_5", "Phase 5 Dislodgements"));
            assertNull(get(dir, SYSTEMS, "parasite_dislodgment_002", "Dislo 2 Triggers"));
        }
    }

    /** SRP 1.10.11 was already used with an SRPMixins version that didn't know it, so the files have both lists */
    @Test
    public void dislodgementListsReplaceOnlyDefaults() throws IOException {
        for (String stamp : new String[]{"1.10.10", "1.10.11"}) {
            File dir = copy("1.10.11");
            Configuration old = new Configuration(new File(new File(CONFIGS, "1.10.10"), SYSTEMS));
            Configuration systems = new Configuration(new File(dir, SYSTEMS));
            for (int phase = 1; phase <= 10; phase++) {
                String category = "parasite_evolution_phases_" + phase;
                systems.getCategory(category).put("Phase " + phase + " Dislodgment", old.getCategory(category).get("Phase " + phase + " Dislodgment"));
            }
            for (String name : new String[]{"Dislo 000 Trigger List", "Dislo 005 Trigger List"}) {
                systems.getCategory("parasite_dislodgment").put(name, old.getCategory("parasite_dislodgment").get(name));
            }
            systems.save();
            set(dir, SYSTEMS, "parasite_evolution_phases_2", "Phase 2 Dislodgment", new String[]{"3"});
            set(dir, SYSTEMS, "parasite_evolution_phases_3", "Phase 3 Dislodgment", new String[]{"3"});
            set(dir, SYSTEMS, "parasite_evolution_phases_3", "Phase 3 Dislodgements", new String[]{"STATS"});
            set(dir, SYSTEMS, "parasite_evolution_phases_4", "Phase 4 Dislodgements", new String[]{"STATS"});
            set(dir, SYSTEMS, "parasite_dislodgment", "Dislo 000 Trigger List", new String[]{"2"});
            set(dir, SYSTEMS, "parasite_dislodgment", "Dislo 005 Trigger List", new String[]{"2"});
            // setting values drops the config version
            for (String fileName : SRPConfigHistory.FILES) new Configuration(new File(dir, fileName), stamp).save();

            migrateAll(dir, "1.10.11");
            assertArrayEquals(new String[]{"POTION_EFFECTS"}, get(dir, SYSTEMS, "parasite_evolution_phases_2", "Phase 2 Dislodgements").getStringList());
            assertArrayEquals(new String[]{"STATS"}, get(dir, SYSTEMS, "parasite_evolution_phases_3", "Phase 3 Dislodgements").getStringList());
            assertArrayEquals(new String[]{"STATS"}, get(dir, SYSTEMS, "parasite_evolution_phases_4", "Phase 4 Dislodgements").getStringList());
            assertArrayEquals(new String[]{"ITEM_PICKUP"}, get(dir, SYSTEMS, "parasite_dislodgment_000", "Dislo 0 Triggers").getStringList());
            assertArrayEquals(new String[]{"ITEM_PICKUP"}, get(dir, SYSTEMS, "parasite_dislodgment_005", "Dislo 5 Triggers").getStringList());
            assertNull(get(dir, SYSTEMS, "parasite_evolution_phases_1", "Phase 1 Dislodgment"));
            assertNull(get(dir, SYSTEMS, "parasite_evolution_phases_3", "Phase 3 Dislodgment"));
        }
    }

    @Test
    public void changedValuesStay() throws IOException {
        File dir = copy("1.9.12");
        // default is 32 in 1.9.12 and 40 from 1.9.13 on
        set(dir, "SRParasitesSystems.cfg", "parasite_collective_consciousness", "Scent Wave Maximum Distance", "33");
        migrateAll(dir, "1.10.9");
        assertEquals("33", get(dir, "SRParasitesSystems.cfg", "parasite_collective_consciousness", "Scent Wave Maximum Distance").getString());
    }

    @Test
    public void filesWithVersionAreNotMigratedAgain() throws IOException {
        File dir = copy("1.9.21");
        migrateAll(dir, "1.9.21");
        set(dir, "SRParasites.cfg", "parasite_properties", "Gnat Cap", "40");
        Configuration config = SRPConfigMigration.loadAndMigrate(new File(dir, "SRParasites.cfg"), "1.9.21");
        assertTrue(config.hasKey("parasite_properties", "Gnat Cap"));
    }

    private File copy(String version) throws IOException {
        File dir = tmp.newFolder();
        for (String fileName : SRPConfigHistory.FILES) {
            Files.copy(new File(new File(CONFIGS, version), fileName).toPath(), new File(dir, fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        return dir;
    }

    private File copyStamped(String version, String stamp) throws IOException {
        File dir = copy(version);
        for (String fileName : SRPConfigHistory.FILES) {
            new Configuration(new File(dir, fileName), stamp).save();
        }
        return dir;
    }

    private static void migrateAll(File dir, String target) {
        for (String fileName : SRPConfigHistory.FILES) {
            SRPConfigMigration.loadAndMigrate(new File(dir, fileName), target);
        }
        SRPConfigMigration.saveMigrated();
    }

    private static Property get(File dir, String fileName, String category, String name) {
        Configuration config = new Configuration(new File(dir, fileName));
        return config.hasKey(category, name) ? config.getCategory(category).get(name) : null;
    }

    private static void set(File dir, String fileName, String category, String name, String value) {
        Configuration config = new Configuration(new File(dir, fileName));
        config.getCategory(category).get(name).set(value);
        config.save();
    }

    private static void set(File dir, String fileName, String category, String name, String[] values) {
        Configuration config = new Configuration(new File(dir, fileName));
        config.getCategory(category).get(name).set(values);
        config.save();
    }

    private static Map<String, Map<String, Property>> readAll(File dir) {
        Map<String, Map<String, Property>> files = new HashMap<>();
        for (String fileName : SRPConfigHistory.FILES) {
            Map<String, Property> properties = new HashMap<>();
            forEachProperty(new Configuration(new File(dir, fileName)), properties::put);
            files.put(fileName, properties);
        }
        return files;
    }

    private static void forEachProperty(Configuration config, java.util.function.BiConsumer<String, Property> consumer) {
        for (String categoryName : config.getCategoryNames()) {
            ConfigCategory category = config.getCategory(categoryName);
            category.getValues().forEach((name, property) -> consumer.accept(category.getQualifiedName() + " | " + name, property));
        }
    }

    private static boolean sameValue(Property a, Property b) {
        return a.isList() == b.isList() && (a.isList() ? Arrays.equals(a.getStringList(), b.getStringList()) : a.getString().equals(b.getString()));
    }

    private static String value(Property property) {
        return property.isList() ? Arrays.toString(property.getStringList()) : property.getString();
    }
}
