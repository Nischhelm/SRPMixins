package srpmixins.util;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Limits a mixin class or config option to the SRP versions from {@link #since()} (inclusive) up to {@link #until()} (exclusive).
 * Without this annotation a mixin applies and a config option is shown with every SRP version.
 * On mixins it's read by {@link srpmixins.SRPMixinPlugin}, which requires the mixin json to use it as its plugin.
 * On config fields it's read by {@link srpmixins.config.ConfigArchive}. Not supported on fields of list or map entries.
 * Check the ranges with the srpCheck Gradle task.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface SRPVersions {
    /** First SRP version this works with, empty for no lower bound */
    String since() default "";

    /** First SRP version this no longer works with, empty for no upper bound */
    String until() default "";
}
