/*
 * Axiora | Injectable.java
 * Marks a service for lazy constructor injection.
 */

package io.axiora.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Injectable
{
}
