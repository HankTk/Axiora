/*
 * Axiora | EventEmitter.java
 * Delivers component events synchronously on the calling thread.
 */

package io.axiora.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class EventEmitter<T>
{
    private final List<Consumer<? super T>> listeners = new ArrayList<>();

    /** Returns a cleanup action that removes this subscription. */
    public Runnable subscribe(Consumer<? super T> listener)
    {
        Objects.requireNonNull(listener);
        Consumer<T> subscription = listener::accept;
        listeners.add(subscription);
        return () -> listeners.remove(subscription);
    }

    public void emit(T value)
    {
        for (var listener : List.copyOf(listeners))
        {
            listener.accept(value);
        }
    }
}
