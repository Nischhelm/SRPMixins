package srpmixins.util;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Limits a mixin class to the SRP versions from {@link #since()} (inclusive) up to {@link #until()} (exclusive).
 * Without this annotation a mixin applies with every SRP version.
 * Only read by {@link srpmixins.SRPMixinPlugin}, which requires the mixin json to use it as its plugin.
 * Check the ranges with the srpCheck Gradle task.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface SRPVersions {
    /** First SRP version this mixin works with, empty for no lower bound */
    String since() default "";

    /** First SRP version this mixin no longer works with, empty for no upper bound */
    String until() default "";
}
