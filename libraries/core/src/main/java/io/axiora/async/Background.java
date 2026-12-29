/*
 * Axiora | Background.java
 * Runs interruptible blocking work on a dedicated virtual thread.
 */

package io.axiora.async;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

public final class Background
{
    private Background()
    {
    }

    public static <T> CompletableFuture<T> submit(Callable<T> work)
    {
        Objects.requireNonNull(work);
        var result = new CompletableFuture<T>();
        Thread worker = Thread.ofVirtual().name("axiora-background").unstarted(() ->
        {
            try
            {
                result.complete(work.call());
            }
            catch (InterruptedException interrupted)
            {
                Thread.currentThread().interrupt();
                result.cancel(false);
            }
            catch (Throwable failure)
            {
                result.completeExceptionally(failure);
            }
        });
        // CompletableFuture.cancel alone does not interrupt the underlying task.
        result.whenComplete((value, failure) ->
        {
            if (result.isCancelled())
            {
                worker.interrupt();
            }
        });
        worker.start();
        return result;
    }
}
