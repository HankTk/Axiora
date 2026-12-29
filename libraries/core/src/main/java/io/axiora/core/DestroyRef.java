/*
 * Axiora | DestroyRef.java
 * Registers cleanup callbacks with the current injector.
 */

package io.axiora.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.Consumer;

public final class DestroyRef
{
    private final Deque<Runnable> callbacks = new ArrayDeque<>();
    private boolean closed;

    DestroyRef()
    {
    }

    public void onDestroy(Runnable callback)
    {
        if (closed)
        {
            throw new IllegalStateException("Scope already destroyed");
        }
        callbacks.addFirst(Objects.requireNonNull(callback));
    }

    void release(Consumer<Throwable> report)
    {
        closed = true;
        while (!callbacks.isEmpty())
        {
            try
            {
                callbacks.removeFirst().run();
            }
            catch (RuntimeException failure)
            {
                report.accept(failure);
            }
        }
    }
}
