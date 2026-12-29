/*
 * Axiora | Input.java
 * Exposes a public signal as a component input.
 */

package io.axiora.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Input
{
    String value() default "";
}
