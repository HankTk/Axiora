/*
 * Axiora | AsyncTaskTest.java
 * Controls completion order independently of the simulated UI queue.
 */

package io.axiora.async;

import io.axiora.core.DestroyRef;
import io.axiora.core.Injector;
import io.axiora.reactive.Effect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static io.axiora.async.AsyncTask.Status.*;
import static org.junit.jupiter.api.Assertions.*;

class AsyncTaskTest
{
    private final Injector owner = new Injector();
    private final ArrayDeque<Runnable> ui = new ArrayDeque<>();
    private final AsyncTask<String> task = new AsyncTask<>(ui::add, owner.get(DestroyRef.class));

    @AfterEach
    void close()
    {
        owner.close();
    }

    private void drain()
    {
        while (!ui.isEmpty())
        {
            ui.removeFirst().run();
        }
    }

    @Test
    void publishesOneCoherentStatePerTransition()
    {
        var seen = new ArrayList<String>();
        try (var effect = Effect.create(() -> seen.add(task.status.get() + "/" + task.value.get())))
        {
            task.start(() -> CompletableFuture.completedFuture("Alex"));
            assertTrue(task.loading.get());
            assertNull(task.value.get());
            drain();
            assertTrue(task.succeeded.get());
            assertEquals(List.of("IDLE/null", "LOADING/null", "SUCCESS/Alex"), seen);
            task.cancel();
            assertEquals(SUCCESS, task.status.get());
        }
    }

    @Test
    void reportsOriginalFailureAndAllowsRetry()
    {
        var failure = new IllegalArgumentException("unavailable");
        task.start(() -> CompletableFuture.failedFuture(new CompletionException(failure)));
        drain();
        assertTrue(task.failed.get());
        assertSame(failure, task.error.get());
        task.start(() ->
        {
            throw failure;
        });
        assertSame(failure, task.error.get());
        task.start(() -> CompletableFuture.completedFuture("Taylor"));
        assertNull(task.error.get());
        drain();
        assertEquals("Taylor", task.value.get());
    }

    @Test
    void supersedesAQueuedResultAndCancelsPendingWork()
    {
        var pending = new CompletableFuture<String>();
        task.start(() -> pending);
        task.start(() -> CompletableFuture.completedFuture("stale"));
        assertTrue(pending.isCancelled());
        var latest = new CompletableFuture<String>();
        task.start(() -> latest);
        drain();
        assertEquals(LOADING, task.status.get());
        latest.complete("latest");
        drain();
        assertEquals("latest", task.value.get());
    }

    @Test
    void ignoresLateCompletionWhenTheSourceRejectsCancellation()
    {
        var old = new CompletableFuture<String>()
        {
            @Override
            public boolean cancel(boolean interrupt)
            {
                return false;
            }
        };
        task.start(() -> old);
        task.start(() -> CompletableFuture.completedFuture("new"));
        drain();
        assertTrue(old.complete("old"));
        drain();
        assertEquals("new", task.value.get());
    }

    @Test
    void manualAndExternalCancellationAreNotFailures()
    {
        var request = new CompletableFuture<String>();
        task.start(() -> request);
        task.cancel();
        assertTrue(request.isCancelled());
        assertTrue(task.cancelled.get());
        drain();
        assertNull(task.error.get());
        var other = new CompletableFuture<String>();
        task.start(() -> other);
        other.cancel(false);
        drain();
        assertEquals(CANCELLED, task.status.get());
        assertFalse(task.loading.get());
    }

    @Test
    void cancellationCannotOverwriteAReentrantReplacement()
    {
        var previous = new CompletableFuture<String>();
        previous.whenComplete((value, failure) ->
                task.start(() -> CompletableFuture.completedFuture("replacement")));
        task.start(() -> previous);
        task.cancel();
        assertTrue(task.loading.get());
        drain();
        assertEquals("replacement", task.value.get());
    }

    @Test
    void destroyedOwnerNeverReceivesQueuedOrPendingUpdates()
    {
        var other = new AsyncTask<String>(ui::add, owner.get(DestroyRef.class));
        var pending = new CompletableFuture<String>();
        other.start(() -> pending);
        task.start(() -> CompletableFuture.completedFuture("stale"));
        var observed = new ArrayList<AsyncTask.Status>();
        try (var effect = Effect.create(() -> observed.add(task.status.get())))
        {
            owner.close();
            assertTrue(pending.isCancelled());
            drain();
            assertEquals(List.of(LOADING), observed);
            assertNull(task.value.get());
            assertThrows(IllegalStateException.class, () -> task.start(CompletableFuture::new));
        }
    }

    @Test
    void cancelsInterruptibleWorkOnAVirtualThread() throws Exception
    {
        var started = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var worker = Background.submit(() ->
        {
            assertTrue(Thread.currentThread().isVirtual());
            started.countDown();
            try
            {
                Thread.sleep(30_000);
                return "unexpected";
            }
            catch (InterruptedException cancelled)
            {
                interrupted.countDown();
                throw cancelled;
            }
        });
        assertTrue(started.await(5, TimeUnit.SECONDS));
        worker.cancel(true);
        assertTrue(interrupted.await(5, TimeUnit.SECONDS));
    }
}
