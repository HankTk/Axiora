/*
 * Axiora | Provider.java
 * Selects one strategy for resolving a component-scoped dependency.
 */

package io.axiora.core;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(
{
})
public @interface Provider
{
    Class<?> provide();
    Class<?> useClass() default void.class;
    Class<?> useFactory() default void.class;
    Class<?> useExisting() default void.class;

    // An empty array means omitted. A single literal can be an empty string.
    String[] useValue() default
    {
    };
}
