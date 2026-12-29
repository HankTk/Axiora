/*
 * Axiora | OnChanges.java
 * Runs after initial input assignment and each subsequent changed binding.
 */

package io.axiora.core;

@FunctionalInterface
public interface OnChanges
{
    void onChanges();
}
