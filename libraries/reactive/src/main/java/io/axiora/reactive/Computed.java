/*
 * Axiora | Computed.java
 * Caches a derived value until one of its source signals changes.
 */

package io.axiora.reactive;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class Computed<T>
{
    private final Supplier<T> calculate;
    private final Map<Signal<?>, Long> versions = new LinkedHashMap<>();
    private T value;
    private boolean valid;
    private boolean computing;

    public Computed(Supplier<T> calculate)
    {
        this.calculate = Objects.requireNonNull(calculate);
    }

    public T get()
    {
        if (computing)
        {
            throw new IllegalStateException("Circular computed dependency");
        }
        if (valid)
        {
            for (var entry : versions.entrySet())
            {
                if (entry.getKey().version() != entry.getValue())
                {
                    valid = false;
                    break;
                }
            }
        }
        if (!valid)
        {
            computing = true;
            versions.clear();
            try
            {
                value = Effect.collect(signal -> versions.putIfAbsent(signal, signal.version()), calculate);
                valid = true;
            }
            finally
            {
                computing = false;
                if (!valid)
                {
                    versions.keySet().forEach(Effect::track);
                    versions.clear();
                }
            }
        }
        // Replay leaf reads so a warm cache still registers the caller's dependencies.
        versions.keySet().forEach(Effect::track);
        return value;
    }
}
