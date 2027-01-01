package srpmixins.config.srpmigration;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;

/**
 * Default values and added properties of the SRP config files of all released SRP versions since 1.9.6.
 * Generated from the default configs in the test resources by SRPConfigHistoryGenerator.
 */
public final class SRPConfigHistory {

    public static final String RESOURCE = "/srpmixins/srp_config_history.json";
    public static final List<String> FILES = Collections.unmodifiableList(Arrays.asList("SRParasites.cfg", "SRParasitesMobs.cfg", "SRParasitesSystems.cfg", "SRParasitesWorld.cfg"));

    private static SRPConfigHistory instance;

    /** All known versions, oldest first */
    public final List<ArtifactVersion> versions = new ArrayList<>();
    /** file -> category -> property -> default values. Only contains properties whose default changed or that got removed */
    private final Map<String, Map<String, Map<String, List<DefaultRun>>>> defaults = new HashMap<>();
    /**
     * per version: file -> category -> properties that were added in that version and still exist in the newest version.
     * Versions without any have the ones that exist at least until the next version with added properties
     */
    private final List<Map<String, Map<String, List<String>>>> addedProperties = new ArrayList<>();

    public static SRPConfigHistory get() {
        if (instance == null) {
            try (InputStream stream = SRPConfigHistory.class.getResourceAsStream(RESOURCE)) {
                if (stream == null) throw new IllegalStateException("Missing " + RESOURCE);
                instance = new SRPConfigHistory(new InputStreamReader(stream, StandardCharsets.UTF_8));
            } catch (Exception e) {
                throw new RuntimeException("Failed to read " + RESOURCE, e);
            }
        }
        return instance;
    }

    SRPConfigHistory(Reader reader) {
        JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
        for (JsonElement version : json.getAsJsonArray("versions")) {
            versions.add(new DefaultArtifactVersion(version.getAsString()));
        }

        for (Map.Entry<String, JsonElement> fileEntry : json.getAsJsonObject("defaults").entrySet()) {
            Map<String, Map<String, List<DefaultRun>>> categories = new HashMap<>();
            for (Map.Entry<String, JsonElement> categoryEntry : fileEntry.getValue().getAsJsonObject().entrySet()) {
                Map<String, List<DefaultRun>> properties = new HashMap<>();
                for (Map.Entry<String, JsonElement> propertyEntry : categoryEntry.getValue().getAsJsonObject().entrySet()) {
                    List<DefaultRun> runs = new ArrayList<>();
                    for (JsonElement run : propertyEntry.getValue().getAsJsonArray()) {
                        JsonArray array = run.getAsJsonArray();
                        runs.add(new DefaultRun(indexOf(array.get(0).getAsString()), indexOf(array.get(1).getAsString()), array.get(2)));
                    }
                    properties.put(propertyEntry.getKey(), runs);
                }
                categories.put(categoryEntry.getKey(), properties);
            }
            defaults.put(fileEntry.getKey(), categories);
        }

        JsonObject added = json.getAsJsonObject("added");
        for (ArtifactVersion version : versions) {
            Map<String, Map<String, List<String>>> files = new HashMap<>();
            JsonElement versionEntry = added.get(version.toString());
            if (versionEntry != null) {
                for (Map.Entry<String, JsonElement> fileEntry : versionEntry.getAsJsonObject().entrySet()) {
                    Map<String, List<String>> categories = new HashMap<>();
                    for (Map.Entry<String, JsonElement> categoryEntry : fileEntry.getValue().getAsJsonObject().entrySet()) {
                        List<String> names = new ArrayList<>();
                        categoryEntry.getValue().getAsJsonArray().forEach(name -> names.add(name.getAsString()));
                        categories.put(categoryEntry.getKey(), names);
                    }
                    files.put(fileEntry.getKey(), categories);
                }
            }
            addedProperties.add(files);
        }
    }

    public ArtifactVersion getNewestVersion() {
        return versions.get(versions.size() - 1);
    }

    private int indexOf(String version) {
        ArtifactVersion artifactVersion = new DefaultArtifactVersion(version);
        for (int i = 0; i < versions.size(); i++) {
            if (versions.get(i).compareTo(artifactVersion) == 0) return i;
        }
        throw new IllegalArgumentException("Unknown version " + version);
    }

    /**
     * @return the index of the newest known version that is not newer than the given one, -1 if it's older than all known versions
     */
    public int floorIndex(ArtifactVersion version) {
        for (int i = versions.size() - 1; i >= 0; i--) {
            if (versions.get(i).compareTo(version) <= 0) return i;
        }
        return -1;
    }

    /**
     * Guesses the version that wrote the given SRP config files, from the properties added in each version.
     * Versions that added no properties can't be told apart from the version before them, so this returns a range.
     *
     * @param configs file name -> loaded config, for the files that exist
     * @return the indices of the oldest and newest version the files could be from
     */
    public int[] detectVersion(Map<String, Configuration> configs) {
        int oldest = 0;
        for (int i = versions.size() - 1; i > 0; i--) {
            if (Boolean.TRUE.equals(containsAll(configs, addedProperties.get(i)))) {
                oldest = i;
                break;
            }
        }
        int newest = versions.size() - 1;
        for (int i = oldest + 1; i < versions.size(); i++) {
            if (!addedProperties.get(i).isEmpty()) {
                newest = i - 1;
                break;
            }
        }
        return new int[]{oldest, newest};
    }

    /**
     * @return null if none of the properties are in files that exist
     */
    @Nullable
    private static Boolean containsAll(Map<String, Configuration> configs, Map<String, Map<String, List<String>>> properties) {
        boolean checkedAny = false;
        for (Map.Entry<String, Map<String, List<String>>> fileEntry : properties.entrySet()) {
            Configuration config = configs.get(fileEntry.getKey());
            if (config == null) continue;
            for (Map.Entry<String, List<String>> categoryEntry : fileEntry.getValue().entrySet()) {
                for (String name : categoryEntry.getValue()) {
                    if (!config.hasKey(categoryEntry.getKey(), name)) return false;
                    checkedAny = true;
                }
            }
        }
        return checkedAny ? true : null;
    }

    /**
     * Removes all properties that still have the default value of one of the versions between oldest and newest
     * (indices), so SRP writes its current default instead.
     */
    public void removeDefaultValues(Configuration config, String fileName, int oldest, int newest) {
        Map<String, Map<String, List<DefaultRun>>> categories = defaults.get(fileName);
        if (categories == null) return;
        categories.forEach((category, properties) -> properties.forEach((name, runs) -> {
            Property property = ConfigMigrator.getProperty(config, category, name);
            if (property == null) return;
            for (DefaultRun run : runs) {
                if (run.from <= newest && run.to >= oldest && run.matches(property)) {
                    config.getCategory(category).remove(name);
                    return;
                }
            }
        }));
    }

    /**
     * @return the default values of a list property in the given version, null if it didn't exist or its default never changed
     */
    @Nullable
    public String[] getDefaultList(String fileName, String category, String name, String version) {
        List<DefaultRun> runs = defaults.getOrDefault(fileName, Collections.emptyMap()).getOrDefault(category, Collections.emptyMap()).get(name);
        if (runs == null) return null;
        int index = indexOf(version);
        for (DefaultRun run : runs) {
            if (run.from > index || run.to < index || !run.value.isJsonArray()) continue;
            List<String> values = new ArrayList<>();
            run.value.getAsJsonArray().forEach(value -> values.add(value.getAsString()));
            return values.toArray(new String[0]);
        }
        return null;
    }

    private static final class DefaultRun {
        final int from;
        final int to;
        final JsonElement value;

        DefaultRun(int from, int to, JsonElement value) {
            this.from = from;
            this.to = to;
            this.value = value;
        }

        boolean matches(Property property) {
            if (!value.isJsonArray()) {
                return !property.isList() && value.getAsString().equals(property.getString());
            }
            if (!property.isList()) return false;
            JsonArray array = value.getAsJsonArray();
            String[] list = property.getStringList();
            if (array.size() != list.length) return false;
            for (int i = 0; i < list.length; i++) {
                if (!array.get(i).getAsString().equals(list[i])) return false;
            }
            return true;
        }
    }
}
