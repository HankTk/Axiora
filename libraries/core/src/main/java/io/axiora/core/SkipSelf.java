/*
 * Axiora | SkipSelf.java
 * Starts dependency lookup at the parent of the current component.
 */

package io.axiora.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface SkipSelf
{
}
