/*
 * Axiora | Inject.java
 * Selects an explicit dependency key for a constructor parameter.
 */

package io.axiora.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Inject
{
    Class<? extends InjectionToken<?>> value();
}
