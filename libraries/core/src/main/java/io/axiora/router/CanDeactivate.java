/*
 * Axiora | CanDeactivate.java
 * Lets the current page cancel navigation before its view is changed.
 */

package io.axiora.router;

@FunctionalInterface
public interface CanDeactivate
{
    boolean canDeactivate(ActivatedRoute destination);
}
