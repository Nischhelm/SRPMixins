package srpmixins.util.adaptation;

import javax.annotation.Nullable;

/**
 * Implemented by ItemStack via mixin, caches the parsed adaptations of a stack
 */
public interface IAdaptationHolder {
    @Nullable Adaptation srpmixins$getAdaptation();
    void srpmixins$setAdaptation(Adaptation adaptation);
}
