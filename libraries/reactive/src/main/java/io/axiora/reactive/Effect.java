/*
 * Axiora | Effect.java
 * Tracks signal dependencies and reruns the task when they change.
 */

package io.axiora.reactive;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Re-runs work when any Signal read during the previous run changes. */
public final class Effect implements AutoCloseable
{
    private static final ThreadLocal<Consumer<Signal<?>>> ACTIVE = new ThreadLocal<>();
    private final Set<Signal<?>> dependencies = new LinkedHashSet<>();
    private final Runnable task;
    private boolean closed;
    private boolean running;

    private Effect(Runnable task)
    {
        this.task = task;
    }

    public static Effect create(Runnable task)
    {
        Effect effect = new Effect(task);
        try
        {
            effect.run();
            return effect;
        }
        catch (RuntimeException | Error error)
        {
            effect.close();
            throw error;
        }
    }

    /** Run lifecycle work without subscribing an enclosing structural effect. */
    public static void untracked(Runnable work)
    {
        collect(null, () ->
        {
            work.run();
            return null;
        });
    }

    static <T> T collect(Consumer<Signal<?>> observer, Supplier<T> calculation)
    {
        var previous = ACTIVE.get();
        ACTIVE.set(observer);
        try
        {
            return calculation.get();
        }
        finally
        {
            if (previous == null)
            {
                ACTIVE.remove();
            }
            else
            {
                ACTIVE.set(previous);
            }
        }
    }

    static void track(Signal<?> signal)
    {
        var observer = ACTIVE.get();
        if (observer != null)
        {
            observer.accept(signal);
        }
    }

    private void subscribe(Signal<?> signal)
    {
        if (!closed && dependencies.add(signal))
        {
            signal.subscribe(this);
        }
    }

    void run()
    {
        if (closed || running)
        {
            return;
        }
        detach();
        running = true;
        try
        {
            collect(this::subscribe, () ->
            {
                task.run();
                return null;
            });
        }
        finally
        {
            running = false;
        }
    }

    private void detach()
    {
        dependencies.forEach(signal -> signal.unsubscribe(this));
        dependencies.clear();
    }

    @Override
    public void close()
    {
        closed = true;
        detach();
    }
}
