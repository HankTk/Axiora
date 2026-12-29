/*
 * Axiora | RouteGuard.java
 * Checks permission before creating a destination component.
 */

package io.axiora.router;

@FunctionalInterface
public interface RouteGuard
{
    boolean canActivate(ActivatedRoute destination);
}
