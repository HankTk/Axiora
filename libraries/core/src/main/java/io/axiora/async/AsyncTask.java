/*
 * Axiora | AsyncTask.java
 * Publishes only the latest request's result during the component lifetime.
 */

package io.axiora.async;

import io.axiora.core.DestroyRef;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

import static io.axiora.reactive.Signals.*;

/** Start, cancel, and dispose on the same UI thread that runs the completion callbacks. */
public final class AsyncTask<T> implements AutoCloseable
{
    public enum Status
    {
        IDLE, LOADING, SUCCESS, FAILED, CANCELLED
    }

    private record State<T>(Status status, T value, Throwable error)
    {
    }

    private final Signal<State<T>> state = signal(new State<>(Status.IDLE, null, null));
    public final Computed<Status> status = computed(() -> state.get().status());
    public final Computed<Boolean> loading = computed(() -> status.get() == Status.LOADING);
    public final Computed<Boolean> succeeded = computed(() -> status.get() == Status.SUCCESS);
    public final Computed<Boolean> failed = computed(() -> status.get() == Status.FAILED);
    public final Computed<Boolean> cancelled = computed(() -> status.get() == Status.CANCELLED);
    public final Computed<T> value = computed(() -> state.get().value());
    public final Computed<Throwable> error = computed(() -> state.get().error());

    private final Executor ui;
    private CompletableFuture<T> pending;
    private long generation;
    private boolean closed;

    public AsyncTask(Executor ui, DestroyRef lifetime)
    {
        this.ui = Objects.requireNonNull(ui);
        lifetime.onDestroy(this::close);
    }

    /** The supplier starts work on the UI thread and must return promptly. */
    public void start(Supplier<CompletableFuture<T>> request)
    {
        Objects.requireNonNull(request);
        if (closed)
        {
            throw new IllegalStateException("AsyncTask already closed");
        }
        long ticket = invalidate();
        if (ticket != generation)
        {
            return;
        }
        state.set(new State<>(Status.LOADING, null, null));
        if (ticket != generation)
        {
            return;
        }
        try
        {
            var future = Objects.requireNonNull(request.get(), "Missing request future");
            if (ticket != generation)
            {
                future.cancel(true);
                return;
            }
            pending = future;
            future.whenCompleteAsync((result, failure) -> finish(ticket, result, failure), ui);
        }
        catch (RuntimeException failure)
        {
            finish(ticket, null, failure);
        }
    }

    private void finish(long ticket, T result, Throwable failure)
    {
        // Even a completed future may have a callback waiting in the JavaFX queue.
        if (ticket != generation || closed)
        {
            return;
        }
        pending = null;
        while ((failure instanceof CompletionException || failure instanceof ExecutionException)
                && failure.getCause() != null)
        {
            failure = failure.getCause();
        }
        if (failure instanceof CancellationException)
        {
            state.set(new State<>(Status.CANCELLED, null, null));
        }
        else if (failure != null)
        {
            state.set(new State<>(Status.FAILED, null, failure));
        }
        else
        {
            state.set(new State<>(Status.SUCCESS, result, null));
        }
    }

    private long invalidate()
    {
        long ticket = ++generation;
        var previous = pending;
        pending = null;
        if (previous != null)
        {
            previous.cancel(true);
        }
        return ticket;
    }

    public void cancel()
    {
        if (closed || !loading.get())
        {
            return;
        }
        // A cancellation callback may synchronously start a replacement request.
        long ticket = invalidate();
        if (ticket == generation)
        {
            state.set(new State<>(Status.CANCELLED, null, null));
        }
    }

    @Override
    public void close()
    {
        if (!closed)
        {
            closed = true;
            invalidate();
        }
    }
}
