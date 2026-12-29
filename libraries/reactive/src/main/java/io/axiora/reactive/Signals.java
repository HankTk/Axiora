/*
 * Axiora | Signals.java
 * Provides factory methods for signals and computed values.
 */

package io.axiora.reactive;

import java.util.function.Supplier;

public final class Signals
{
    private Signals()
    {
    }

    public static <T> Signal<T> signal(T initial)
    {
        return new Signal<>(initial);
    }

    public static <T> Computed<T> computed(Supplier<T> calculation)
    {
        return new Computed<>(calculation);
    }
}
