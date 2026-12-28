package srpmixins.srpcheck;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.util.Textifier;
import org.objectweb.asm.util.TraceMethodVisitor;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;

/**
 * Checks SRPMixins' mixins on SRP classes against several SRP versions: target classes, injector targets
 * (method selectors and @At targets incl. ordinals), shadows, accessors/invokers and the SRP members the mixin code uses.
 * Writes a markdown report with the versions each mixin works on.
 * <p>
 * Args: --mixins &lt;classes dir&gt;... --lib &lt;jar&gt;... --srp &lt;label&gt;=&lt;jar or dir&gt;... (oldest first) --out &lt;file&gt;
 */
public class SRPMixinCheck {
    private static final String MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;";
    private static final String SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;";
    private static final String OVERWRITE = "Lorg/spongepowered/asm/mixin/Overwrite;";
    private static final String ACCESSOR = "Lorg/spongepowered/asm/mixin/gen/Accessor;";
    private static final String INVOKER = "Lorg/spongepowered/asm/mixin/gen/Invoker;";
    private static final String WRAP_METHOD = "Lcom/llamalad7/mixinextras/injector/wrapmethod/WrapMethod;";
    private static final String MODIFY_CONSTANT = "Lorg/spongepowered/asm/mixin/injection/ModifyConstant;";
    private static final String CONFIG_TOGGLE = "Lfermiumbooter/annotations/MixinConfig$ConfigToggle;";
    private static final String CONFIG_TOGGLES = "Lfermiumbooter/annotations/MixinConfig$ConfigToggleContainer;";
    private static final String CONFIG_NAME = "Lnet/minecraftforge/common/config/Config$Name;";
    private static final String CONFIG_PACKAGE = "srpmixins/config/folders/";
    private static final String SRP_VERSIONS = "Lsrpmixins/util/SRPVersions;";
    private static final String SRP_PACKAGE = "com/dhanantry/";

    // ---------------- class loading ----------------

    interface ClassSource {
        byte[] get(String name) throws IOException;
    }

    static ClassSource open(File file) throws IOException {
        if (file.isDirectory()) return name -> {
            Path p = file.toPath().resolve(name + ".class");
            return Files.exists(p) ? Files.readAllBytes(p) : null;
        };
        JarFile jar = new JarFile(file);
        return name -> {
            ZipEntry entry = jar.getEntry(name + ".class");
            if (entry == null) return null;
            try (InputStream in = jar.getInputStream(entry)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                return out.toByteArray();
            }
        };
    }

    static ClassNode read(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, ClassReader.SKIP_FRAMES);
        return node;
    }

    static class Pool {
        final List<ClassSource> sources;
        final Map<String, Optional<ClassNode>> cache = new HashMap<>();

        Pool(List<ClassSource> sources) {
            this.sources = sources;
        }

        ClassNode get(String name) {
            Optional<ClassNode> cached = cache.get(name);
            if (cached == null) {
                cached = Optional.empty();
                try {
                    for (ClassSource source : sources) {
                        byte[] bytes = source.get(name);
                        if (bytes != null) {
                            cached = Optional.of(read(bytes));
                            break;
                        }
                    }
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
                cache.put(name, cached);
            }
            return cached.orElse(null);
        }
    }

    // ---------------- annotations ----------------

    static List<AnnotationNode> annotations(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        List<AnnotationNode> list = new ArrayList<>();
        if (visible != null) list.addAll(visible);
        if (invisible != null) list.addAll(invisible);
        return list;
    }

    static AnnotationNode find(List<AnnotationNode> list, String desc) {
        for (AnnotationNode a : list) if (a.desc.equals(desc)) return a;
        return null;
    }

    static Object value(AnnotationNode a, String key) {
        if (a == null || a.values == null) return null;
        for (int i = 0; i < a.values.size(); i += 2) if (a.values.get(i).equals(key)) return a.values.get(i + 1);
        return null;
    }

    @SuppressWarnings("unchecked")
    static <T> List<T> list(Object o) {
        if (o == null) return Collections.emptyList();
        if (o instanceof List) return (List<T>) o;
        return Collections.singletonList((T) o);
    }

    static String shortDesc(AnnotationNode a) {
        String d = a.desc;
        return "@" + d.substring(d.lastIndexOf('/') + 1, d.length() - 1);
    }

    // ---------------- member strings ----------------

    static class Member {
        String owner, name, desc;

        static Member parse(String s) {
            Member m = new Member();
            int semi = s.indexOf(';');
            int paren = s.indexOf('(');
            int colon = s.indexOf(':');
            if (s.startsWith("L") && semi > 0 && (paren < 0 || semi < paren) && (colon < 0 || semi < colon)) {
                m.owner = s.substring(1, semi);
                s = s.substring(semi + 1);
                paren = s.indexOf('(');
                colon = s.indexOf(':');
            }
            if (paren >= 0) {
                m.name = s.substring(0, paren);
                m.desc = s.substring(paren);
            } else if (colon >= 0) {
                m.name = s.substring(0, colon);
                m.desc = s.substring(colon + 1);
            } else m.name = s;
            return m;
        }

        boolean matches(String owner, String name, String desc) {
            if (this.owner != null && !this.owner.equals(owner)) return false;
            if (this.name.equals("*")) return true;
            if (this.name.endsWith("*")) {
                if (!name.startsWith(this.name.substring(0, this.name.length() - 1))) return false;
            } else if (!this.name.equals(name)) return false;
            return this.desc == null || this.desc.equals(desc);
        }
    }

    // ---------------- results ----------------

    enum Status {OK, PARTIAL, FAIL}

    static class Result {
        final Set<String> errors = new LinkedHashSet<>();
        final Set<String> warnings = new LinkedHashSet<>();

        Status status() {
            return !errors.isEmpty() ? Status.FAIL : !warnings.isEmpty() ? Status.PARTIAL : Status.OK;
        }
    }

    static class MixinInfo {
        ClassNode node;
        String name;
        List<String> targets = new ArrayList<>();
        String toggle = "";
        String since = "", until = "";
        Map<String, Result> results = new LinkedHashMap<>();
        /** label -> target method -> normalized code */
        Map<String, Map<String, String>> code = new LinkedHashMap<>();
    }

    static class ConfigOption {
        String name;
        String since = "", until = "";
        /** @SRPVersions ranges of the mixins toggled by this option */
        final List<String[]> mixinRanges = new ArrayList<>();
    }

    // ---------------- checking ----------------

    final List<String> labels = new ArrayList<>();
    final Map<String, Pool> pools = new LinkedHashMap<>();
    final Map<String, Pool> srpOnly = new LinkedHashMap<>();
    /** Member names that mixins add to SRP classes, so references to them aren't reported as missing */
    final Map<String, Set<String>> addedMembers = new HashMap<>();

    /** Config path -> option, for all options that toggle mixins */
    final Map<String, ConfigOption> options = new TreeMap<>();

    void collectOptions(List<ClassNode> classes) {
        Map<String, ConfigOption> all = new HashMap<>();
        for (ClassNode c : classes) {
            if (!c.name.startsWith(CONFIG_PACKAGE)) continue;
            Object dir = c.fields.stream().filter(f -> f.name.equals("DIR")).map(f -> f.value).findFirst().orElse(null);
            for (FieldNode f : c.fields) {
                List<AnnotationNode> anns = annotations(f.visibleAnnotations, f.invisibleAnnotations);
                Object name = value(find(anns, CONFIG_NAME), "value");
                if (dir == null || name == null) continue;
                ConfigOption option = new ConfigOption();
                option.name = dir + "." + name;
                AnnotationNode versions = find(anns, SRP_VERSIONS);
                if (value(versions, "since") != null) option.since = (String) value(versions, "since");
                if (value(versions, "until") != null) option.until = (String) value(versions, "until");
                all.put(option.name, option);
            }
        }
        for (ClassNode c : classes) {
            List<AnnotationNode> anns = annotations(c.visibleAnnotations, c.invisibleAnnotations);
            if (find(anns, MIXIN) == null) continue;
            List<AnnotationNode> toggles = new ArrayList<>(list(value(find(anns, CONFIG_TOGGLES), "value")));
            if (find(anns, CONFIG_TOGGLE) != null) toggles.add(find(anns, CONFIG_TOGGLE));
            AnnotationNode versions = find(anns, SRP_VERSIONS);
            String since = (String) value(versions, "since"), until = (String) value(versions, "until");
            for (AnnotationNode toggle : toggles) {
                String name = value(toggle, "category") + "." + value(toggle, "name");
                ConfigOption option = all.get(name);
                if (option == null) {
                    System.out.println("Config option of mixin " + c.name + " not found: " + name);
                    continue;
                }
                option.mixinRanges.add(new String[]{since == null ? "" : since, until == null ? "" : until});
                options.put(name, option);
            }
        }
    }

    /** Versions where the option is archived (or shown, if archived is false) while its mixins say the opposite */
    List<String> optionMismatches(ConfigOption option, boolean archived) {
        return labels.stream()
                .filter(l -> inRange(l, option.since, option.until) != archived)
                .filter(l -> option.mixinRanges.stream().anyMatch(r -> inRange(l, r[0], r[1])) == archived)
                .collect(Collectors.toList());
    }

    void check(MixinInfo mixin, String label) {
        Pool pool = pools.get(label);
        Pool srp = srpOnly.get(label);
        Result r = new Result();
        mixin.results.put(label, r);
        Map<String, List<Result>> handlers = new LinkedHashMap<>();

        // Mixin skips missing target classes as long as one exists
        List<ClassNode> targets = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String t : mixin.targets) {
            if (!t.startsWith(SRP_PACKAGE)) continue;
            ClassNode node = srp.get(t);
            if (node == null) missing.add(simple(t));
            else targets.add(node);
        }
        collectCode(mixin, label, targets);
        if (targets.isEmpty()) {
            r.errors.add("target class missing: " + String.join(", ", missing));
            return;
        }

        for (FieldNode f : mixin.node.fields) {
            List<AnnotationNode> anns = annotations(f.visibleAnnotations, f.invisibleAnnotations);
            if (find(anns, SHADOW) == null) continue;
            for (ClassNode t : targets) {
                String err = checkField(pool, t, f.name, f.desc);
                if (err != null) r.errors.add("@Shadow field " + f.name + ": " + err + " in " + simple(t.name));
            }
        }

        for (MethodNode m : mixin.node.methods) {
            List<AnnotationNode> anns = annotations(m.visibleAnnotations, m.invisibleAnnotations);
            AnnotationNode shadow = find(anns, SHADOW);
            AnnotationNode overwrite = find(anns, OVERWRITE);
            AnnotationNode accessor = find(anns, ACCESSOR);
            AnnotationNode invoker = find(anns, INVOKER);
            if (shadow != null || overwrite != null) {
                String prefix = shadow != null && value(shadow, "prefix") != null ? (String) value(shadow, "prefix") : "shadow$";
                String name = m.name.startsWith(prefix) ? m.name.substring(prefix.length()) : m.name;
                for (ClassNode t : targets) {
                    String err = checkMethod(pool, t, name, m.desc, overwrite != null);
                    if (err != null) r.errors.add((shadow != null ? "@Shadow " : "@Overwrite ") + name + m.desc + ": " + err + " in " + simple(t.name));
                }
                if (overwrite != null) checkReferences(r, pool, m);
                continue;
            }
            if (accessor != null) {
                String name = value(accessor, "value") != null ? (String) value(accessor, "value") : decapitalize(stripPrefix(m.name, "get", "is", "set"));
                Type[] params = Type.getArgumentTypes(m.desc);
                Type type = params.length == 1 ? params[0] : Type.getReturnType(m.desc);
                for (ClassNode t : targets) {
                    String err = checkField(pool, t, name, type.getDescriptor());
                    if (err != null) r.errors.add("@Accessor " + name + ": " + err + " in " + simple(t.name));
                }
                continue;
            }
            if (invoker != null) {
                String name = value(invoker, "value") != null ? (String) value(invoker, "value") : decapitalize(stripPrefix(m.name, "invoke", "call"));
                for (ClassNode t : targets) {
                    String err = checkMethod(pool, t, name, m.desc, false);
                    if (err != null) r.errors.add("@Invoker " + name + m.desc + ": " + err + " in " + simple(t.name));
                }
                continue;
            }
            for (AnnotationNode a : anns) {
                if (value(a, "method") == null && !a.desc.equals(WRAP_METHOD)) continue;
                Result handler = new Result();
                checkInjector(handler, pool, m, a, targets);
                handlers.computeIfAbsent(variantGroup(m.name), k -> new ArrayList<>()).add(handler);
            }
            checkReferences(r, pool, m);
        }
        // Handlers named x and xLatest/xLegacy are alternatives for different SRP versions, one of them matching is enough
        for (List<Result> group : handlers.values()) {
            if (group.stream().anyMatch(h -> h.errors.isEmpty())) {
                for (Result h : group) if (h.errors.isEmpty()) r.warnings.addAll(h.warnings);
            } else for (Result h : group) {
                r.errors.addAll(h.errors);
                r.warnings.addAll(h.warnings);
            }
        }
    }

    /** Handlers named x_1_10_9 are the variant of x for that SRP version */
    private static final java.util.regex.Pattern VERSION_SUFFIX = java.util.regex.Pattern.compile("(_\\d+)+$");

    static String variantGroup(String handlerName) {
        for (String suffix : new String[]{"Latest", "Legacy"})
            if (handlerName.endsWith(suffix)) return handlerName.substring(0, handlerName.length() - suffix.length());
        return VERSION_SUFFIX.matcher(handlerName).replaceFirst("");
    }

    void checkInjector(Result r, Pool pool, MethodNode handler, AnnotationNode a, List<ClassNode> targets) {
        String what = shortDesc(a) + " " + handler.name;
        List<String> selectors = list(value(a, "method"));
        List<AnnotationNode> ats = new ArrayList<>();
        if (a.desc.equals(MODIFY_CONSTANT)) {
            for (AnnotationNode c : SRPMixinCheck.<AnnotationNode>list(value(a, "constant"))) ats.add(constantAt(c));
        } else ats.addAll(SRPMixinCheck.<AnnotationNode>list(value(a, "at")));
        if (ats.isEmpty()) ats.add(null); // @WrapMethod, @ModifyConstant without constants

        int total = 0;
        for (String sel : selectors) {
            Member selector = Member.parse(sel);
            int methods = 0;
            int selTotal = 0;
            for (ClassNode t : targets) {
                for (MethodNode m : t.methods) {
                    if (!selector.matches(t.name, m.name, m.desc)) continue;
                    methods++;
                    for (AnnotationNode at : ats) selTotal += Math.abs(countAt(m, at));
                }
            }
            // selectors for methods that only exist in other SRP versions are normal, only report existing methods where nothing matches
            if (selectors.size() > 1 && methods > 0 && selTotal == 0 && !isSrgName(selector.name))
                r.warnings.add(what + ": nothing matches in " + sel);
            total += selTotal;
        }
        // a method only inherited by one of several target classes can't be targeted there, the injector silently skips that class
        if (targets.size() > 1) for (String sel : selectors) {
            Member selector = Member.parse(sel);
            if (isSrgName(selector.name)) continue;
            for (ClassNode t : targets) {
                if (t.methods.stream().anyMatch(m -> selector.matches(t.name, m.name, m.desc))) continue;
                for (ClassNode sup = t.superName == null ? null : pool.get(t.superName); sup != null; sup = sup.superName == null ? null : pool.get(sup.superName)) {
                    ClassNode s = sup;
                    if (s.methods.stream().anyMatch(m -> selector.matches(s.name, m.name, m.desc))) {
                        // fine if the class it's inherited from is a target too
                        if (targets.stream().noneMatch(x -> x.name.equals(s.name)))
                            r.warnings.add(what + ": " + sel + " is only inherited in " + simple(t.name) + " (from " + simple(s.name) + "), so nothing is targeted there");
                        break;
                    }
                }
            }
        }
        if (total == 0) {
            // require = 0: matching nothing is expected on some versions
            Set<String> into = Integer.valueOf(0).equals(value(a, "require")) ? r.warnings : r.errors;
            StringBuilder sb = new StringBuilder(what).append(" matches nothing (method ").append(String.join(", ", selectors));
            for (AnnotationNode at : ats) if (at != null) sb.append("; ").append(describeAt(at));
            into.add(sb.append(")").toString());
            return;
        }
        if (ats.size() > 1) {
            for (AnnotationNode at : ats) {
                int c = 0;
                for (String sel : selectors) {
                    Member selector = Member.parse(sel);
                    for (ClassNode t : targets)
                        for (MethodNode m : t.methods)
                            if (selector.matches(t.name, m.name, m.desc)) c += Math.abs(countAt(m, at));
                }
                if (c == 0) r.warnings.add(what + ": nothing matches " + describeAt(at));
            }
        }
    }

    /** remap = false injectors sometimes list the SRG name too, for overrides of MC methods */
    static boolean isSrgName(String name) {
        return name.startsWith("func_") || name.startsWith("field_");
    }

    static AnnotationNode constantAt(AnnotationNode constant) {
        AnnotationNode at = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/At;");
        at.values = new ArrayList<>(Arrays.asList("value", "CONSTANT"));
        List<String> args = new ArrayList<>();
        if (constant.values != null) for (int i = 0; i < constant.values.size(); i += 2) {
            String key = (String) constant.values.get(i);
            Object v = constant.values.get(i + 1);
            if (key.equals("ordinal")) {
                at.values.add("ordinal");
                at.values.add(v);
            } else if (key.endsWith("Value")) args.add(key + "=" + (v instanceof Type ? ((Type) v).getInternalName() : v));
        }
        at.values.add("args");
        at.values.add(args);
        return at;
    }

    static String describeAt(AnnotationNode at) {
        if (at == null) return "";
        String v = (String) value(at, "value");
        Object target = value(at, "target");
        List<String> args = list(value(at, "args"));
        Object ordinal = value(at, "ordinal");
        return "@At " + v + (target != null ? " " + target : "") + (args.isEmpty() ? "" : " " + args) + (ordinal != null ? " ordinal " + ordinal : "");
    }

    /** Number of matching instructions, -1 if this kind of injection point isn't checked */
    static int countAt(MethodNode m, AnnotationNode at) {
        if (at == null) return 1;
        String v = (String) value(at, "value");
        int ordinal = value(at, "ordinal") != null ? (Integer) value(at, "ordinal") : -1;
        String target = (String) value(at, "target");
        int opcode = value(at, "opcode") != null ? (Integer) value(at, "opcode") : -1;
        int count = 0;
        switch (v) {
            case "HEAD":
            case "TAIL":
                return 1;
            case "RETURN":
                for (AbstractInsnNode insn : m.instructions.toArray())
                    if (insn.getOpcode() >= Opcodes.IRETURN && insn.getOpcode() <= Opcodes.RETURN) count++;
                break;
            case "INVOKE":
            case "INVOKE_ASSIGN":
            case "INVOKE_STRING": {
                if (target == null) return -1;
                Member t = Member.parse(target);
                for (AbstractInsnNode insn : m.instructions.toArray())
                    if (insn instanceof MethodInsnNode) {
                        MethodInsnNode mi = (MethodInsnNode) insn;
                        if (t.matches(mi.owner, mi.name, mi.desc)) count++;
                    }
                break;
            }
            case "FIELD": {
                if (target == null) return -1;
                Member t = Member.parse(target);
                for (AbstractInsnNode insn : m.instructions.toArray())
                    if (insn instanceof FieldInsnNode) {
                        FieldInsnNode fi = (FieldInsnNode) insn;
                        // with args "array=...", opcode is the array instruction's
                        boolean arrayAccess = SRPMixinCheck.<String>list(value(at, "args")).stream().anyMatch(a -> a.startsWith("array="));
                        if (t.matches(fi.owner, fi.name, fi.desc) && (opcode < 0 || arrayAccess || opcode == fi.getOpcode())) count++;
                    }
                break;
            }
            case "NEW": {
                if (target == null) return -1;
                Member t = Member.parse(target);
                String owner;
                if (target.startsWith("(")) { // constructor descriptor returning the new type
                    owner = Type.getReturnType(target).getInternalName();
                    t.owner = owner;
                    t.desc = target.substring(0, target.indexOf(')') + 1) + "V";
                } else owner = t.owner != null ? t.owner : target.startsWith("L") && target.endsWith(";") ? target.substring(1, target.length() - 1) : target;
                for (AbstractInsnNode insn : m.instructions.toArray()) {
                    if (t.owner != null && t.desc != null) {
                        if (insn instanceof MethodInsnNode && ((MethodInsnNode) insn).name.equals("<init>")
                                && ((MethodInsnNode) insn).owner.equals(owner) && ((MethodInsnNode) insn).desc.equals(t.desc)) count++;
                    } else if (insn.getOpcode() == Opcodes.NEW && ((TypeInsnNode) insn).desc.equals(owner)) count++;
                }
                break;
            }
            case "CONSTANT": {
                List<String> args = list(value(at, "args"));
                if (args.isEmpty()) return -1;
                for (AbstractInsnNode insn : m.instructions.toArray())
                    for (String arg : args) if (matchesConstant(insn, arg)) count++;
                break;
            }
            default:
                return -1;
        }
        if (ordinal >= 0) return count > ordinal ? 1 : 0;
        return count;
    }

    static boolean matchesConstant(AbstractInsnNode insn, String arg) {
        int eq = arg.indexOf('=');
        if (eq < 0) return false;
        String key = arg.substring(0, eq).trim();
        String val = arg.substring(eq + 1).trim();
        Object c = constantOf(insn);
        try {
            switch (key) {
                case "intValue":
                    return c instanceof Integer && c.equals(Integer.parseInt(val));
                case "floatValue":
                    return c instanceof Float && c.equals(Float.parseFloat(val));
                case "longValue":
                    return c instanceof Long && c.equals(Long.parseLong(val.replace("L", "")));
                case "doubleValue":
                    return c instanceof Double && c.equals(Double.parseDouble(val));
                case "stringValue":
                    return c instanceof String && c.equals(val);
                case "classValue": {
                    String internal = val.replace('.', '/');
                    if (c instanceof Type && ((Type) c).getInternalName().equals(internal)) return true;
                    return (insn.getOpcode() == Opcodes.INSTANCEOF || insn.getOpcode() == Opcodes.CHECKCAST) && ((TypeInsnNode) insn).desc.equals(internal);
                }
                case "nullValue":
                    return insn.getOpcode() == Opcodes.ACONST_NULL;
            }
        } catch (NumberFormatException ignored) {
        }
        return false;
    }

    static Object constantOf(AbstractInsnNode insn) {
        int op = insn.getOpcode();
        if (op >= Opcodes.ICONST_M1 && op <= Opcodes.ICONST_5) return op - Opcodes.ICONST_0;
        if (op == Opcodes.LCONST_0 || op == Opcodes.LCONST_1) return (long) (op - Opcodes.LCONST_0);
        if (op >= Opcodes.FCONST_0 && op <= Opcodes.FCONST_2) return (float) (op - Opcodes.FCONST_0);
        if (op == Opcodes.DCONST_0 || op == Opcodes.DCONST_1) return (double) (op - Opcodes.DCONST_0);
        if (op == Opcodes.BIPUSH || op == Opcodes.SIPUSH) return ((IntInsnNode) insn).operand;
        if (insn instanceof LdcInsnNode) return ((LdcInsnNode) insn).cst;
        return null;
    }

    /** null if found, error text otherwise. Superclasses that can't be loaded count as found */
    String checkField(Pool pool, ClassNode start, String name, String desc) {
        String otherDesc = null;
        for (ClassNode c = start; c != null; ) {
            for (FieldNode f : c.fields)
                if (f.name.equals(name)) {
                    if (f.desc.equals(desc)) return null;
                    otherDesc = f.desc;
                }
            if (c.superName == null) break;
            ClassNode sup = pool.get(c.superName);
            if (sup == null) return otherDesc == null ? null : "type is " + otherDesc + ", not " + desc;
            c = sup;
        }
        return otherDesc != null ? "type is " + otherDesc + ", not " + desc : "missing";
    }

    String checkMethod(Pool pool, ClassNode start, String name, String desc, boolean ownClassOnly) {
        Set<String> otherDescs = new TreeSet<>();
        Deque<String> queue = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        queue.add(start.name);
        boolean unknown = false;
        while (!queue.isEmpty()) {
            String n = queue.poll();
            if (!seen.add(n)) continue;
            ClassNode c = n.equals(start.name) ? start : pool.get(n);
            if (c == null) {
                unknown = true;
                continue;
            }
            for (MethodNode m : c.methods)
                if (m.name.equals(name)) {
                    if (m.desc.equals(desc)) return null;
                    otherDescs.add(m.desc);
                }
            if (ownClassOnly) break;
            if (c.superName != null) queue.add(c.superName);
            if (c.interfaces != null) queue.addAll(c.interfaces);
        }
        if (!otherDescs.isEmpty()) return "only " + String.join(", ", otherDescs);
        return unknown ? null : "missing";
    }

    void checkReferences(Result r, Pool pool, MethodNode m) {
        if (m.instructions == null) return;
        for (AbstractInsnNode insn : m.instructions.toArray()) {
            // only a warning: the code using it may be behind an SRP version check
            String err = referenceError(pool, insn);
            if (err != null) r.warnings.add("uses " + err);
        }
    }

    String referenceError(Pool pool, AbstractInsnNode insn) {
        if (insn instanceof MethodInsnNode) {
            MethodInsnNode mi = (MethodInsnNode) insn;
            String owner = arrayElement(mi.owner);
            if (!owner.startsWith(SRP_PACKAGE)) return null;
            ClassNode c = pool.get(owner);
            if (c == null) return "missing class " + simple(owner);
            if (isAdded(pool, c, mi.name)) return null;
            String err = checkMethod(pool, c, mi.name, mi.desc, false);
            return err == null ? null : simple(owner) + "." + mi.name + mi.desc + " (" + err + ")";
        }
        if (insn instanceof FieldInsnNode) {
            FieldInsnNode fi = (FieldInsnNode) insn;
            if (!fi.owner.startsWith(SRP_PACKAGE)) return null;
            ClassNode c = pool.get(fi.owner);
            if (c == null) return "missing class " + simple(fi.owner);
            if (isAdded(pool, c, fi.name)) return null;
            String err = checkField(pool, c, fi.name, fi.desc);
            return err == null ? null : simple(fi.owner) + "." + fi.name + " (" + err + ")";
        }
        if (insn instanceof TypeInsnNode) {
            String t = arrayElement(((TypeInsnNode) insn).desc);
            if (t.startsWith(SRP_PACKAGE) && pool.get(t) == null) return "missing class " + simple(t);
        }
        if (insn instanceof LdcInsnNode && ((LdcInsnNode) insn).cst instanceof Type) {
            Type t = (Type) ((LdcInsnNode) insn).cst;
            if (t.getSort() == Type.OBJECT && t.getInternalName().startsWith(SRP_PACKAGE) && pool.get(t.getInternalName()) == null)
                return "missing class " + simple(t.getInternalName());
        }
        return null;
    }

    boolean isAdded(Pool pool, ClassNode c, String member) {
        for (ClassNode k = c; k != null; k = k.superName == null ? null : pool.get(k.superName)) {
            Set<String> added = addedMembers.get(k.name);
            if (added != null && added.contains(member)) return true;
        }
        return false;
    }

    static String arrayElement(String internal) {
        if (!internal.startsWith("[")) return internal;
        Type t = Type.getType(internal).getElementType();
        return t.getSort() == Type.OBJECT ? t.getInternalName() : "";
    }

    static String simple(String internal) {
        return internal.substring(internal.lastIndexOf('/') + 1);
    }

    static String stripPrefix(String s, String... prefixes) {
        for (String p : prefixes) if (s.startsWith(p) && s.length() > p.length()) return s.substring(p.length());
        return s;
    }

    static String decapitalize(String s) {
        return s.isEmpty() ? s : Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    // ---------------- code comparison ----------------

    /** Normalized bytecode of the target methods the mixin's injectors and overwrites hit, by "Class.name(desc)" */
    void collectCode(MixinInfo mixin, String label, List<ClassNode> targets) {
        Map<String, String> code = new TreeMap<>();
        mixin.code.put(label, code);
        for (MethodNode m : mixin.node.methods) {
            List<AnnotationNode> anns = annotations(m.visibleAnnotations, m.invisibleAnnotations);
            List<Member> selectors = new ArrayList<>();
            if (find(anns, OVERWRITE) != null) selectors.add(Member.parse(m.name + m.desc));
            for (AnnotationNode a : anns)
                for (String sel : SRPMixinCheck.<String>list(value(a, "method"))) selectors.add(Member.parse(sel));
            for (Member selector : selectors)
                for (ClassNode t : targets)
                    for (MethodNode tm : t.methods)
                        if (tm.instructions != null && selector.matches(t.name, tm.name, tm.desc))
                            code.put(simple(t.name) + "." + tm.name + tm.desc, normalizedCode(t, tm, new HashSet<>()));
        }
    }

    /** Instructions without debug info, including the lambdas the method defines */
    static String normalizedCode(ClassNode owner, MethodNode m, Set<String> seen) {
        if (!seen.add(m.name + m.desc)) return "";
        Textifier text = new Textifier();
        m.accept(new TraceMethodVisitor(text));
        StringWriter out = new StringWriter();
        text.print(new PrintWriter(out));
        StringBuilder sb = new StringBuilder();
        for (String line : out.toString().split("\n")) {
            String l = line.trim();
            if (l.isEmpty() || l.startsWith("LINENUMBER") || l.startsWith("LOCALVARIABLE") || l.startsWith("MAXSTACK") || l.startsWith("MAXLOCALS") || l.startsWith("FRAME")) continue;
            sb.append(LAMBDA_NAME.matcher(l).replaceAll("lambda\\$")).append('\n');
        }
        for (AbstractInsnNode insn : m.instructions.toArray()) {
            if (!(insn instanceof InvokeDynamicInsnNode)) continue;
            for (Object arg : ((InvokeDynamicInsnNode) insn).bsmArgs) {
                if (!(arg instanceof Handle) || !((Handle) arg).getOwner().equals(owner.name)) continue;
                Handle h = (Handle) arg;
                for (MethodNode lm : owner.methods)
                    if (lm.name.equals(h.getName()) && lm.desc.equals(h.getDesc()) && lm.instructions != null)
                        sb.append("lambda {\n").append(normalizedCode(owner, lm, seen)).append("}\n");
            }
        }
        return sb.toString();
    }

    private static final java.util.regex.Pattern LAMBDA_NAME = java.util.regex.Pattern.compile("lambda\\$[\\w$]*?\\$\\d+");

    /** Versions the mixin was written or reviewed against: 1.9.21 for mixins without a lower bound, the newest version for mixins without an upper bound */
    List<String> reviewed(MixinInfo m) {
        List<String> r = new ArrayList<>();
        if (m.since.isEmpty()) r.add(labels.get(0));
        if (m.until.isEmpty()) r.add(labels.get(labels.size() - 1));
        if (r.isEmpty()) r.add(labels.stream().filter(l -> compareVersions(l, m.since) >= 0).findFirst().orElse(labels.get(labels.size() - 1)));
        r.removeIf(l -> m.code.get(l).isEmpty());
        return r;
    }

    /** Every target method has the code of one of the reviewed versions */
    boolean sameAsReviewed(MixinInfo m, String label) {
        return !m.code.get(label).isEmpty() && !reviewed(m).isEmpty() && changedMethods(m, Collections.singletonList(label)).isEmpty();
    }

    /** Letter per distinct target code, "-" without target classes */
    Map<String, String> variants(MixinInfo m) {
        Map<Map<String, String>, String> letters = new LinkedHashMap<>();
        Map<String, String> result = new LinkedHashMap<>();
        for (String l : labels) {
            Map<String, String> code = m.code.get(l);
            result.put(l, code.isEmpty() ? "-" : letters.computeIfAbsent(code, k -> String.valueOf((char) ('A' + letters.size()))));
        }
        return result;
    }

    /** Versions inside the @SRPVersions range whose target code differs from the reviewed one */
    List<String> unreviewedInRange(MixinInfo m) {
        List<String> list = new ArrayList<>();
        if (reviewed(m).isEmpty()) return list;
        for (String l : labels) if (inRange(l, m.since, m.until) && m.results.get(l).status() != Status.FAIL && !sameAsReviewed(m, l)) list.add(l);
        return list;
    }

    /** Versions outside the @SRPVersions range where the mixin applies and the target code is the reviewed one */
    List<String> widenable(MixinInfo m) {
        List<String> list = new ArrayList<>();
        for (String l : labels) if (!inRange(l, m.since, m.until) && m.results.get(l).status() != Status.FAIL && sameAsReviewed(m, l)) list.add(l);
        return list;
    }

    /** Target methods that differ from the reviewed code, with the versions they differ on */
    Map<String, List<String>> changedMethods(MixinInfo m, List<String> versions) {
        Map<String, List<String>> changed = new TreeMap<>();
        List<String> reviewed = reviewed(m);
        for (String l : versions) {
            Map<String, String> code = m.code.get(l);
            Set<String> keys = new TreeSet<>(code.keySet());
            for (String r : reviewed) keys.addAll(m.code.get(r).keySet());
            for (String k : keys) {
                boolean same = false;
                for (String r : reviewed) if (Objects.equals(m.code.get(r).get(k), code.get(k))) same = true;
                if (!same) changed.computeIfAbsent(k, x -> new ArrayList<>()).add(l);
            }
        }
        return changed;
    }

    // ---------------- main ----------------

    public static void main(String[] args) throws IOException {
        List<File> mixinDirs = new ArrayList<>();
        List<ClassSource> libs = new ArrayList<>();
        Map<String, File> srps = new LinkedHashMap<>();
        File out = null;
        for (int i = 0; i < args.length; i += 2) {
            switch (args[i]) {
                case "--mixins":
                    mixinDirs.add(new File(args[i + 1]));
                    break;
                case "--lib":
                    libs.add(open(new File(args[i + 1])));
                    break;
                case "--srp": {
                    int eq = args[i + 1].indexOf('=');
                    srps.put(args[i + 1].substring(0, eq), new File(args[i + 1].substring(eq + 1)));
                    break;
                }
                case "--out":
                    out = new File(args[i + 1]);
                    break;
                default:
                    throw new IllegalArgumentException(args[i]);
            }
        }
        new SRPMixinCheck().run(mixinDirs, libs, srps, out);
    }

    void run(List<File> mixinDirs, List<ClassSource> libs, Map<String, File> srps, File out) throws IOException {
        for (Map.Entry<String, File> e : srps.entrySet()) {
            labels.add(e.getKey());
            ClassSource srp = open(e.getValue());
            srpOnly.put(e.getKey(), new Pool(Collections.singletonList(srp)));
            List<ClassSource> sources = new ArrayList<>();
            sources.add(srp);
            sources.addAll(libs);
            pools.put(e.getKey(), new Pool(sources));
        }

        List<ClassNode> classes = new ArrayList<>();
        for (File dir : mixinDirs) {
            if (!dir.isDirectory()) continue;
            try (Stream<Path> walk = Files.walk(dir.toPath())) {
                for (Path p : walk.filter(p -> p.toString().endsWith(".class")).collect(Collectors.toList()))
                    classes.add(read(Files.readAllBytes(p)));
            }
        }

        collectOptions(classes);

        List<MixinInfo> mixins = new ArrayList<>();
        List<ClassNode> others = new ArrayList<>();
        for (ClassNode c : classes) {
            List<AnnotationNode> anns = annotations(c.visibleAnnotations, c.invisibleAnnotations);
            AnnotationNode mixin = find(anns, MIXIN);
            if (mixin == null) {
                others.add(c);
                continue;
            }
            MixinInfo info = new MixinInfo();
            info.node = c;
            info.name = c.name.replace("srpmixins/mixin/", "").replace('/', '.');
            for (Type t : SRPMixinCheck.<Type>list(value(mixin, "value"))) info.targets.add(t.getInternalName());
            for (String t : SRPMixinCheck.<String>list(value(mixin, "targets"))) info.targets.add(t.replace('.', '/'));
            AnnotationNode toggle = find(anns, CONFIG_TOGGLE);
            if (toggle != null && value(toggle, "name") != null) info.toggle = (String) value(toggle, "name");
            AnnotationNode versions = find(anns, SRP_VERSIONS);
            if (versions != null) {
                if (value(versions, "since") != null) info.since = (String) value(versions, "since");
                if (value(versions, "until") != null) info.until = (String) value(versions, "until");
            }
            if (info.targets.stream().noneMatch(t -> t.startsWith(SRP_PACKAGE))) continue;
            mixins.add(info);
            for (String t : info.targets) {
                Set<String> added = addedMembers.computeIfAbsent(t, k -> new HashSet<>());
                for (MethodNode m : c.methods) added.add(m.name);
                for (FieldNode f : c.fields) added.add(f.name);
            }
        }
        mixins.sort(Comparator.comparing(m -> m.name));

        List<MixinInfo> neverPresent = new ArrayList<>();
        for (MixinInfo m : mixins) {
            for (String label : labels) check(m, label);
            boolean allMissing = m.results.values().stream().allMatch(r -> r.errors.stream().anyMatch(e -> e.startsWith("target class missing")));
            if (allMissing) neverPresent.add(m);
        }
        mixins.removeAll(neverPresent);

        Map<String, Map<String, Set<String>>> otherRefs = new TreeMap<>();
        for (ClassNode c : others) {
            for (String label : labels) {
                Pool pool = pools.get(label);
                for (MethodNode m : c.methods) {
                    if (m.instructions == null) continue;
                    for (AbstractInsnNode insn : m.instructions.toArray()) {
                        String err = referenceError(pool, insn);
                        if (err != null)
                            otherRefs.computeIfAbsent(c.name.replace('/', '.'), k -> new TreeMap<>()).computeIfAbsent(err, k -> new LinkedHashSet<>()).add(label);
                    }
                }
            }
        }

        write(out, mixins, neverPresent, otherRefs);
    }

    // ---------------- report ----------------

    String ranges(Collection<String> versions) {
        List<int[]> runs = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            if (!versions.contains(labels.get(i))) continue;
            if (!runs.isEmpty() && runs.get(runs.size() - 1)[1] == i - 1) runs.get(runs.size() - 1)[1] = i;
            else runs.add(new int[]{i, i});
        }
        return runs.stream().map(r -> r[0] == r[1] ? labels.get(r[0]) : labels.get(r[0]) + "–" + labels.get(r[1])).collect(Collectors.joining(", "));
    }

    String suggestion(MixinInfo m) {
        List<Integer> ok = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) if (m.results.get(labels.get(i)).status() != Status.FAIL) ok.add(i);
        if (ok.isEmpty()) return "never";
        if (ok.get(ok.size() - 1) - ok.get(0) + 1 != ok.size()) return "gaps: " + ranges(ok.stream().map(labels::get).collect(Collectors.toList()));
        if (ok.size() == labels.size()) return "all";
        String since = ok.get(0) > 0 ? "since " + labels.get(ok.get(0)) : "";
        int last = ok.get(ok.size() - 1);
        String until = last < labels.size() - 1 ? "until " + labels.get(last + 1).replace("-dev", "") : "";
        return (since + " " + until).trim();
    }

    /** Versions in the mixin's @SRPVersions range where it's broken */
    List<String> brokenInRange(MixinInfo m) {
        List<String> broken = new ArrayList<>();
        for (String l : labels)
            if (inRange(l, m.since, m.until) && m.results.get(l).status() == Status.FAIL) broken.add(l);
        return broken;
    }

    static boolean inRange(String label, String since, String until) {
        return (since.isEmpty() || compareVersions(label, since) >= 0) && (until.isEmpty() || compareVersions(label, until) < 0);
    }

    static int compareVersions(String a, String b) {
        String[] x = a.replace("-dev", "").split("\\."), y = b.replace("-dev", "").split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int c = Integer.compare(i < x.length ? Integer.parseInt(x[i]) : 0, i < y.length ? Integer.parseInt(y[i]) : 0);
            if (c != 0) return c;
        }
        return 0;
    }

    static String declared(MixinInfo m) {
        if (m.since.isEmpty() && m.until.isEmpty()) return "all";
        return ((m.since.isEmpty() ? "" : "since " + m.since) + " " + (m.until.isEmpty() ? "" : "until " + m.until)).trim();
    }

    static String symbol(Status s) {
        switch (s) {
            case OK:
                return "✓";
            case PARTIAL:
                return "~";
            default:
                return "✗";
        }
    }

    void appendOptions(StringBuilder sb, boolean archived) {
        for (ConfigOption option : options.values()) {
            List<String> versions = optionMismatches(option, archived);
            if (!versions.isEmpty()) sb.append("- ").append(option.name).append(" — **").append(ranges(versions)).append("**\n");
        }
    }

    void write(File out, List<MixinInfo> mixins, List<MixinInfo> neverPresent, Map<String, Map<String, Set<String>>> otherRefs) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# SRPMixins mixins on SRP classes per SRP version\n\n");
        sb.append("Generated by the srpCheck Gradle task. ✓ = everything matches, ~ = some selectors/@Ats of an injector match nothing or the mixin code uses SRP members that don't exist (fine if behind a version check), ✗ = broken.\n");
        sb.append("Not checked: LOAD/STORE/expression injection points (counted as matching), @Slice bounds, @Local captures, and whether the matched code still means the same.\n");
        sb.append("Code comparison: the letters in the matrix group versions by the bytecode of the target methods the injectors hit (debug info ignored, lambdas included). ")
                .append("Reviewed code = the code in 1.9.21 for mixins without a lower bound and in ").append(labels.get(labels.size() - 1)).append(" for mixins without an upper bound.\n\n");

        Map<String, Integer> bySuggestion = new TreeMap<>();
        for (MixinInfo m : mixins) bySuggestion.merge(suggestion(m), 1, Integer::sum);
        sb.append("## Summary\n\n").append(mixins.size()).append(" mixins checked.\n\n| works | mixins |\n|---|---|\n");
        bySuggestion.forEach((k, v) -> sb.append("| ").append(k).append(" | ").append(v).append(" |\n"));

        List<MixinInfo> wrongRange = mixins.stream().filter(m -> !brokenInRange(m).isEmpty()).collect(Collectors.toList());
        sb.append("\n## @SRPVersions ranges containing broken versions (").append(wrongRange.size()).append(")\n\n");
        for (MixinInfo m : wrongRange)
            sb.append("- ").append(m.name).append(": ").append(declared(m)).append(", broken on **").append(ranges(brokenInRange(m))).append("**, works ").append(suggestion(m)).append("\n");

        List<MixinInfo> unreviewed = mixins.stream().filter(m -> !unreviewedInRange(m).isEmpty()).collect(Collectors.toList());
        sb.append("\n## @SRPVersions ranges with target code that differs from the reviewed code (").append(unreviewed.size()).append(")\n\n");
        for (MixinInfo m : unreviewed) {
            sb.append("### ").append(m.name).append("\n\n").append(declared(m)).append(", reviewed: ").append(String.join(", ", reviewed(m)))
                    .append(", differs on **").append(ranges(unreviewedInRange(m))).append("**\n\n");
            changedMethods(m, unreviewedInRange(m)).forEach((k, v) -> sb.append("- ").append(k).append(" — ").append(ranges(v)).append("\n"));
            sb.append("\n");
        }

        List<MixinInfo> wider = mixins.stream().filter(m -> !widenable(m).isEmpty()).collect(Collectors.toList());
        sb.append("## Versions outside the @SRPVersions range with the reviewed target code (").append(wider.size()).append(")\n\n");
        sb.append("The mixin applies there and the methods it hits are identical, so the range can likely be widened. Other code (handlers, config setup, version checks) isn't compared.\n\n");
        for (MixinInfo m : wider)
            sb.append("- ").append(m.name).append(": ").append(declared(m)).append(", same code on **").append(ranges(widenable(m))).append("**\n");

        sb.append("\n## Config options archived on versions where their mixins apply\n\n");
        appendOptions(sb, true);
        sb.append("\n## Config options shown on versions where none of their mixins apply\n\n");
        sb.append("Fine if other code still uses them or if the range of the mixins has a gap.\n\n");
        appendOptions(sb, false);

        sb.append("\n## Matrix\n\n| mixin | toggle | @SRPVersions | ");
        for (String l : labels) sb.append(l).append(" | ");
        sb.append("works |\n|---|---|---|");
        for (String ignored : labels) sb.append("---|");
        sb.append("---|\n");
        for (MixinInfo m : mixins) {
            sb.append("| ").append(m.name).append(" | ").append(m.toggle).append(" | ").append(brokenInRange(m).isEmpty() ? "" : "⚠ ").append(declared(m)).append(" | ");
            Map<String, String> variants = variants(m);
            for (String l : labels) sb.append(symbol(m.results.get(l).status())).append(variants.get(l)).append(" | ");
            sb.append(suggestion(m)).append(" |\n");
        }

        sb.append("\n## Problems\n\n");
        for (MixinInfo m : mixins) {
            Map<String, Set<String>> byProblem = new LinkedHashMap<>();
            for (String l : labels) {
                Result r = m.results.get(l);
                for (String e : r.errors) byProblem.computeIfAbsent("✗ " + e, k -> new LinkedHashSet<>()).add(l);
                for (String w : r.warnings) byProblem.computeIfAbsent("~ " + w, k -> new LinkedHashSet<>()).add(l);
            }
            if (byProblem.isEmpty()) continue;
            sb.append("### ").append(m.name).append("\n\n");
            byProblem.forEach((p, v) -> sb.append("- ").append(p).append(" — **").append(ranges(v)).append("**\n"));
            sb.append("\n");
        }

        sb.append("## Mixins whose SRP target classes exist in no checked version\n\n");
        for (MixinInfo m : neverPresent) sb.append("- ").append(m.name).append(" (").append(m.targets.stream().map(SRPMixinCheck::simple).collect(Collectors.joining(", "))).append(")\n");

        sb.append("\n## Non-mixin classes using SRP members that are missing in some versions\n\n");
        otherRefs.forEach((c, refs) -> {
            sb.append("### ").append(c.replace("srpmixins.", "")).append("\n\n");
            refs.forEach((ref, v) -> sb.append("- ").append(ref).append(" — **").append(ranges(v)).append("**\n"));
            sb.append("\n");
        });

        out.getParentFile().mkdirs();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(out), "UTF-8")) {
            w.write(sb.toString());
        }
        System.out.println("SRP mixin check: " + mixins.size() + " mixins, " + wrongRange.size() + " with broken versions in their @SRPVersions range, "
                + unreviewed.size() + " with changed target code in their range, " + wider.size() + " could be widened, "
                + options.values().stream().filter(o -> !optionMismatches(o, true).isEmpty()).count() + " config options wrongly archived, report at " + out);
        bySuggestion.forEach((k, v) -> System.out.println("  " + k + ": " + v));
    }
}
