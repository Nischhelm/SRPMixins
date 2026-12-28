package srpmixins.config;

import meldexun.betterconfig.ConfigUtil;
import meldexun.betterconfig.TypeUtil;
import meldexun.betterconfig.api.tree.IConfigCategory;
import meldexun.betterconfig.api.tree.IConfigContext;
import meldexun.betterconfig.api.tree.IConfigElement;
import meldexun.betterconfig.api.tree.IConfigList;
import meldexun.betterconfig.api.tree.IConfigValue;
import net.minecraftforge.common.config.Config;
import srpmixins.Tags;
import srpmixins.util.SRPVersion;
import srpmixins.util.SRPVersions;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Keeps config options that do nothing with the installed SRP version (see {@link SRPVersions}) in general.Archived, under their normal path.
 * All archived options are put back before the config is loaded, so their fields always have the configured value.
 * Options of list entries are archived in a category per entry, named after its index, and only if they aren't on their default value.
 */
public class ConfigArchive<T extends IConfigContext<T>> {
    public static final String NAME = "Archived";

    private static ConfigArchive<?> instance;

    private final IConfigCategory<T> general;
    private final T context;
    /** Config fields per class that BetterConfig still gets to see */
    private final Map<Type, Field[]> visibleFields = new HashMap<>();

    private ConfigArchive(IConfigCategory<T> general, T context) {
        this.general = general;
        this.context = context;
    }

    /** Puts all archived options back to their normal path */
    public static <T extends IConfigContext<T>> void restore(IConfigCategory<T> general, T context) {
        instance = new ConfigArchive<>(general, context);
        IConfigCategory<T> archive = general.getSubCategories().remove(NAME);
        if (archive != null) merge(archive, general);
    }

    /** Archives the options not used with the installed SRP version and hides them from BetterConfig. Needs the config to be loaded already */
    public static void archive() {
        if (instance == null) return;
        try {
            instance.archiveUnused();
        } catch (ReflectiveOperationException | RuntimeException e) {
            Tags.LOGGER.error("SRPMixins could not archive the config options unused with this SRP version, they stay in their normal categories", e);
        }
    }

    private void archiveUnused() throws ReflectiveOperationException {
        //BetterConfig loads, saves and displays exactly the fields in these caches
        Map<Type, Field[]> staticFields = getFieldCache("STATIC_FIELDS");
        Map<Type, Field[]> nonStaticFields = getFieldCache("NON_STATIC_FIELDS");

        IConfigCategory<T> archive = this.context.createCategory();
        List<Field> visible = this.archive(ConfigHandler.class, null, this.general, archive);
        if (isEmpty(archive)) visible.removeIf(field -> getName(field).equals(NAME));
        else this.general.getSubCategories().put(NAME, archive);

        nonStaticFields.putAll(this.visibleFields);
        staticFields.put(ConfigHandler.class, visible.toArray(new Field[0]));
    }

    /**
     * @param defaults instance with the default values if the category is a list entry, otherwise null
     * @return the fields of the given class that aren't archived
     */
    private List<Field> archive(Type type, Object defaults, IConfigCategory<T> category, IConfigCategory<T> archive) throws ReflectiveOperationException {
        List<Field> visible = new ArrayList<>();
        for (Field field : ConfigUtil.getConfigFields(type, type == ConfigHandler.class)) {
            String name = getName(field);
            SRPVersions versions = field.getAnnotation(SRPVersions.class);
            if (versions != null && !SRPVersion.isBetween(versions.since(), versions.until())) {
                if (defaults != null && isDefault(category.getElements().get(name), field, defaults)) category.getElements().remove(name);
                else if (ConfigUtil.isCategory(field.getGenericType())) move(category.getSubCategories(), archive.getSubCategories(), name);
                else move(category.getElements(), archive.getElements(), name);
                continue;
            }
            if (ConfigUtil.isNonMapCategory(field.getGenericType()) && !name.equals(NAME)) {
                IConfigCategory<T> subCategory = category.getSubCategories().getOrDefault(name, this.context.createCategory());
                IConfigCategory<T> subArchive = this.context.createCategory();
                List<Field> subVisible = this.archive(field.getGenericType(), defaults != null ? field.get(defaults) : null, subCategory, subArchive);
                this.visibleFields.put(field.getGenericType(), subVisible.toArray(new Field[0]));
                if (!isEmpty(subArchive)) archive.getSubCategories().put(name, subArchive);
                if (subVisible.isEmpty()) {
                    if (isEmpty(subCategory)) category.getSubCategories().remove(name);
                    continue;
                }
            }
            if (ConfigUtil.isList(field.getGenericType())) this.archiveListEntries(field, name, category, archive);
            visible.add(field);
        }
        return visible;
    }

    @SuppressWarnings("unchecked")
    private void archiveListEntries(Field field, String name, IConfigCategory<T> category, IConfigCategory<T> archive) throws ReflectiveOperationException {
        Type entryType = TypeUtil.getComponentOrElementType(field.getGenericType());
        if (!ConfigUtil.isNonMapCategory(entryType)) return;

        //Archived entries of a list that was removed from the config
        category.getSubCategories().remove(name);

        Object defaults = TypeUtil.newInstance(entryType);
        //Also needed for empty lists, as they can get filled later
        List<Field> visible = this.archive(entryType, defaults, this.context.createCategory(), this.context.createCategory());
        this.visibleFields.put(entryType, visible.toArray(new Field[0]));

        IConfigElement<T> list = category.getElements().get(name);
        if (!(list instanceof IConfigList)) return;
        IConfigCategory<T> listArchive = this.context.createCategory();
        List<IConfigElement<T>> entries = ((IConfigList<T>) list).getList();
        for (int i = 0; i < entries.size(); i++) {
            if (!(entries.get(i) instanceof IConfigCategory)) continue;
            IConfigCategory<T> entryArchive = this.context.createCategory();
            this.archive(entryType, defaults, (IConfigCategory<T>) entries.get(i), entryArchive);
            if (!isEmpty(entryArchive)) listArchive.getSubCategories().put(String.valueOf(i), entryArchive);
        }
        if (!isEmpty(listArchive)) archive.getSubCategories().put(name, listArchive);
    }

    private static boolean isDefault(IConfigElement<?> element, Field field, Object defaults) throws ReflectiveOperationException {
        return element != null && toString(element).equals(TypeUtil.toString(field.getGenericType(), field.get(defaults)));
    }

    /** Same format as {@link TypeUtil#toString(Type, Object)} for values and lists of values */
    private static String toString(IConfigElement<?> element) {
        if (element instanceof IConfigValue) return ((IConfigValue<?>) element).getValue();
        if (element instanceof IConfigList) return ((IConfigList<?>) element).getList().stream().map(ConfigArchive::toString).collect(Collectors.joining(", ", "[", "]"));
        return "";
    }

    @SuppressWarnings("unchecked")
    private static Map<Type, Field[]> getFieldCache(String name) throws ReflectiveOperationException {
        Field cache = ConfigUtil.class.getDeclaredField(name);
        cache.setAccessible(true);
        return (Map<Type, Field[]>) cache.get(null);
    }

    private static String getName(Field field) {
        Config.Name name = field.getAnnotation(Config.Name.class);
        return name != null ? name.value() : field.getName();
    }

    private static <E> void move(Map<String, E> from, Map<String, E> to, String name) {
        E entry = from.remove(name);
        if (entry != null) to.put(name, entry);
    }

    /** Options that are also in their normal category keep the value from there */
    private static <T extends IConfigContext<T>> void merge(IConfigCategory<T> from, IConfigCategory<T> to) {
        from.getElements().forEach(to.getElements()::putIfAbsent);
        from.getSubCategories().forEach((name, category) -> {
            IConfigElement<T> list = to.getElements().get(name);
            if (list instanceof IConfigList) {
                mergeListEntries(category, ((IConfigList<T>) list).getList());
                return;
            }
            IConfigCategory<T> existing = to.getSubCategories().putIfAbsent(name, category);
            if (existing != null) merge(category, existing);
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends IConfigContext<T>> void mergeListEntries(IConfigCategory<T> from, List<IConfigElement<T>> to) {
        for (int i = 0; i < to.size(); i++) {
            IConfigCategory<T> entry = from.getSubCategories().get(String.valueOf(i));
            if (entry != null && to.get(i) instanceof IConfigCategory) merge(entry, (IConfigCategory<T>) to.get(i));
        }
    }

    private static boolean isEmpty(IConfigCategory<?> category) {
        return category.getElements().isEmpty() && category.getSubCategories().isEmpty();
    }
}
