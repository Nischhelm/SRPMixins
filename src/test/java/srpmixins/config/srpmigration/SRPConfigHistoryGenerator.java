package srpmixins.config.srpmigration;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import com.google.gson.GsonBuilder;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.relauncher.FMLInjectionData;

/**
 * Generates the SRPConfigHistory resource from the default configs of all SRP versions in the test resources.
 * Run with the generateSrpConfigHistory gradle task after adding the default configs of a new SRP version.
 */
public final class SRPConfigHistoryGenerator {

    public static final String FIRST_VERSION = "1.9.6";

    public static void main(String[] args) throws IOException {
        initForge();
        Files.write(new File(args[1]).toPath(), generate(new File(args[0])).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Forge's Configuration needs the Minecraft directory, which is only set when the game is launched
     */
    public static void initForge() {
        try {
            Field field = FMLInjectionData.class.getDeclaredField("minecraftHome");
            field.setAccessible(true);
            if (field.get(null) == null) field.set(null, new File("."));
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /** file -> category -> property -> value (String or List of Strings) */
    private static Map<String, Map<String, Map<String, Object>>> read(File versionDir) {
        Map<String, Map<String, Map<String, Object>>> files = new TreeMap<>();
        for (String fileName : SRPConfigHistory.FILES) {
            Configuration config = new Configuration(new File(versionDir, fileName));
            Map<String, Map<String, Object>> categories = new TreeMap<>();
            for (String categoryName : config.getCategoryNames()) {
                ConfigCategory category = config.getCategory(categoryName);
                Map<String, Object> properties = new TreeMap<>();
                for (Map.Entry<String, Property> entry : category.getValues().entrySet()) {
                    Property property = entry.getValue();
                    properties.put(entry.getKey(), property.isList() ? Arrays.asList(property.getStringList()) : property.getString());
                }
                categories.put(category.getQualifiedName(), properties);
            }
            files.put(fileName, categories);
        }
        return files;
    }

    public static List<String> getVersions(File configsDir) {
        DefaultArtifactVersion first = new DefaultArtifactVersion(FIRST_VERSION);
        return Arrays.stream(Objects.requireNonNull(configsDir.listFiles(File::isDirectory)))
                .map(File::getName)
                .map(DefaultArtifactVersion::new)
                .filter(version -> version.compareTo(first) >= 0)
                .sorted()
                .map(DefaultArtifactVersion::toString)
                .collect(Collectors.toList());
    }

    public static String generate(File configsDir) {
        List<String> versions = getVersions(configsDir);
        List<Map<String, Map<String, Map<String, Object>>>> configs = versions.stream().map(version -> read(new File(configsDir, version))).collect(Collectors.toList());
        Map<String, Map<String, Map<String, Object>>> newest = configs.get(configs.size() - 1);

        Map<String, Map<String, Map<String, List<List<Object>>>>> defaults = new TreeMap<>();
        for (String fileName : SRPConfigHistory.FILES) {
            TreeSet<String> categories = new TreeSet<>();
            configs.forEach(config -> categories.addAll(config.get(fileName).keySet()));
            for (String category : categories) {
                TreeSet<String> names = new TreeSet<>();
                configs.forEach(config -> names.addAll(config.get(fileName).getOrDefault(category, new TreeMap<>()).keySet()));
                for (String name : names) {
                    List<List<Object>> runs = new ArrayList<>();
                    Object previous = null;
                    for (int i = 0; i < versions.size(); i++) {
                        Object value = configs.get(i).get(fileName).getOrDefault(category, new TreeMap<>()).get(name);
                        if (value != null && value.equals(previous)) {
                            runs.get(runs.size() - 1).set(1, versions.get(i));
                        } else if (value != null) {
                            runs.add(new ArrayList<>(Arrays.asList(versions.get(i), versions.get(i), value)));
                        }
                        previous = value;
                    }
                    boolean inNewest = newest.get(fileName).getOrDefault(category, new TreeMap<>()).containsKey(name);
                    boolean changed = runs.stream().map(run -> run.get(2)).distinct().count() > 1;
                    if (changed || !inNewest) {
                        defaults.computeIfAbsent(fileName, k -> new TreeMap<>()).computeIfAbsent(category, k -> new TreeMap<>()).put(name, runs);
                    }
                }
            }
        }

        Map<String, Map<String, Map<String, List<String>>>> added = new TreeMap<>(Comparator.comparing(DefaultArtifactVersion::new));
        for (int i = 1; i < versions.size(); i++) {
            Map<String, Map<String, List<String>>> properties = getAdded(configs, i, configs.subList(configs.size() - 1, configs.size()));
            if (!properties.isEmpty()) added.put(versions.get(i), properties);
        }
        int next = versions.size();
        for (int i = versions.size() - 1; i > 0; i--) {
            if (!added.containsKey(versions.get(i))) {
                Map<String, Map<String, List<String>>> properties = getAdded(configs, i, configs.subList(i, next));
                if (properties.isEmpty()) continue;
                added.put(versions.get(i), properties);
            }
            next = i;
        }

        Map<String, Object> json = new TreeMap<>();
        json.put("versions", versions);
        json.put("defaults", defaults);
        json.put("added", added);
        return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json) + "\n";
    }

    /** file -> category -> properties that were added in the version with the given index and exist in all given configs */
    private static Map<String, Map<String, List<String>>> getAdded(List<Map<String, Map<String, Map<String, Object>>>> configs, int index, List<Map<String, Map<String, Map<String, Object>>>> existsIn) {
        Map<String, Map<String, List<String>>> added = new TreeMap<>();
        for (String fileName : SRPConfigHistory.FILES) {
            Map<String, Map<String, Object>> previousFile = configs.get(index - 1).get(fileName);
            for (Map.Entry<String, Map<String, Object>> category : configs.get(index).get(fileName).entrySet()) {
                for (String name : category.getValue().keySet()) {
                    if (previousFile.getOrDefault(category.getKey(), new TreeMap<>()).containsKey(name)) continue;
                    if (existsIn.stream().allMatch(config -> config.get(fileName).getOrDefault(category.getKey(), new TreeMap<>()).containsKey(name))) {
                        added.computeIfAbsent(fileName, k -> new TreeMap<>()).computeIfAbsent(category.getKey(), k -> new ArrayList<>()).add(name);
                    }
                }
            }
        }
        return added;
    }
}
