package srpmixins;

import fermiumbooter.FermiumMixinPlugin;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.MixinService;
import srpmixins.util.SRPVersion;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies FermiumBooter's per class toggles. With SRP versions newer than 1.9.21 only applies mixins annotated with
 * {@link srpmixins.util.SupportsLatestSRP} or {@link srpmixins.util.OnlyLatestSRP}, with SRP 1.9.21 skips the latter.
 */
public class SRPMixinPlugin extends FermiumMixinPlugin {
    private static final String SUPPORTS_LATEST_SRP = "Lsrpmixins/util/SupportsLatestSRP;";
    private static final String ONLY_LATEST_SRP = "Lsrpmixins/util/OnlyLatestSRP;";

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean onlyLatest = hasAnnotation(mixinClassName, ONLY_LATEST_SRP);
        if (SRPVersion.isLegacy() ? onlyLatest : !onlyLatest && !hasAnnotation(mixinClassName, SUPPORTS_LATEST_SRP)) return false;
        return super.shouldApplyMixin(targetClassName, mixinClassName);
    }

    private static boolean hasAnnotation(String mixinClassName, String desc) {
        ClassNode node;
        try {
            node = MixinService.getService().getBytecodeProvider().getClassNode(mixinClassName);
        } catch (Exception e) {
            Tags.LOGGER.error("SRPMixins: could not read annotations of mixin {}, not applying it", mixinClassName, e);
            return false;
        }
        List<AnnotationNode> annotations = new ArrayList<>();
        if (node.visibleAnnotations != null) annotations.addAll(node.visibleAnnotations);
        if (node.invisibleAnnotations != null) annotations.addAll(node.invisibleAnnotations);
        for (AnnotationNode annotation : annotations)
            if (desc.equals(annotation.desc)) return true;
        return false;
    }
}
