/*
 * Axiora | Signal.java
 * Stores a value and notifies subscribed effects when it changes.
 */

package io.axiora.reactive;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;

/** Reactive writable value. Mutate on the UI thread when used with a View. */
public final class Signal<T>
{
    private T value;
    private long version;

    long version()
    {
        return version;
    }
    private final Set<Effect> subscribers = new LinkedHashSet<>();

    public Signal(T initialValue)
    {
        value = initialValue;
    }

    public T get()
    {
        Effect.track(this);
        return value;
    }

    public void set(T next)
    {
        if (Objects.equals(value, next))
        {
            return;
        }
        value = next;
        version++;
        for (Effect subscriber : List.copyOf(subscribers))
        {
            subscriber.run();
        }
    }

    public void update(UnaryOperator<T> updater)
    {
        set(updater.apply(value));
    }

    void subscribe(Effect effect)
    {
        subscribers.add(effect);
    }

    void unsubscribe(Effect effect)
    {
        subscribers.remove(effect);
    }
}
