/*
 * Axiora | Route.java
 * Maps a path pattern to a component and an optional activation guard.
 */

package io.axiora.router;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({})
public @interface Route
{
    String path();
    Class<?> component();
    Class<? extends RouteGuard> guard() default RouteGuard.class;
}
