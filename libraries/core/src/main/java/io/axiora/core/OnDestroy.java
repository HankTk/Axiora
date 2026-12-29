/*
 * Axiora | OnDestroy.java
 * Releases resources when the owning scope closes.
 */

package io.axiora.core;

@FunctionalInterface
public interface OnDestroy
{
    void onDestroy();
}
