package srpmixins.util;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a mixin class that only gets applied with SRP versions newer than 1.9.21, see {@link SRPVersion}.
 * Only read by {@link srpmixins.SRPMixinPlugin}, which requires the mixin json to use it as its plugin.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface OnlyLatestSRP {
}
