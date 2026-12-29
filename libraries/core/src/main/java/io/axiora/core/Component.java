/*
 * Axiora | Component.java
 * Declares a component's selector, resources, providers, and child components.
 */

package io.axiora.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component
{
    String selector();
    String templateUrl();
    Class<?> routes() default void.class;
    String styleUrl() default "";
    String globalStyleUrl() default "";
    String[] globalStyleUrls() default
    {
    };
    String[] globalScriptUrls() default
    {
    };
    ViewEncapsulation encapsulation() default ViewEncapsulation.EMULATED;
    Provider[] providers() default
    {
    };
    Class<?>[] imports() default
    {
    };
}
