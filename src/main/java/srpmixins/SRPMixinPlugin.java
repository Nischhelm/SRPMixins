package srpmixins;

import fermiumbooter.FermiumMixinPlugin;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.MixinService;
import srpmixins.util.SRPVersion;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies FermiumBooter's per class toggles. Skips mixins annotated with {@link srpmixins.util.SRPVersions} whose range
 * doesn't contain the installed SRP version.
 */
public class SRPMixinPlugin extends FermiumMixinPlugin {
    private static final String SRP_VERSIONS = "Lsrpmixins/util/SRPVersions;";

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        AnnotationNode versions;
        try {
            versions = getAnnotation(mixinClassName, SRP_VERSIONS);
        } catch (Exception e) {
            Tags.LOGGER.error("SRPMixins: could not read annotations of mixin {}, not applying it", mixinClassName, e);
            return false;
        }
        if (versions != null) {
            String since = getValue(versions, "since");
            String until = getValue(versions, "until");
            if (!SRPVersion.isBetween(since, until)) {
                Tags.LOGGER.debug("SRPMixins: skipping mixin {}, made for SRP versions {} to {}", mixinClassName, since.isEmpty() ? "any" : since, until.isEmpty() ? "any" : "before " + until);
                return false;
            }
        }
        return super.shouldApplyMixin(targetClassName, mixinClassName);
    }

    private static AnnotationNode getAnnotation(String mixinClassName, String desc) throws Exception {
        ClassNode node = MixinService.getService().getBytecodeProvider().getClassNode(mixinClassName);
        List<AnnotationNode> annotations = new ArrayList<>();
        if (node.visibleAnnotations != null) annotations.addAll(node.visibleAnnotations);
        if (node.invisibleAnnotations != null) annotations.addAll(node.invisibleAnnotations);
        for (AnnotationNode annotation : annotations)
            if (desc.equals(annotation.desc)) return annotation;
        return null;
    }

    private static String getValue(AnnotationNode annotation, String key) {
        if (annotation.values != null)
            for (int i = 0; i < annotation.values.size(); i += 2)
                if (key.equals(annotation.values.get(i))) return (String) annotation.values.get(i + 1);
        return "";
    }
}
