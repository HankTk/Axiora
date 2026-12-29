/*
 * Axiora | Routes.java
 * Defines an ordered table of application routes.
 */

package io.axiora.router;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Routes
{
    Route[] value();
    String initial() default "/";
}
