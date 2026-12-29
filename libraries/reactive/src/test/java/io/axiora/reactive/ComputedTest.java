/*
 * Axiora | ComputedTest.java
 * Verifies lazy caching and dependency propagation through nested computations.
 */

package io.axiora.reactive;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static io.axiora.reactive.Signals.*;
import static org.junit.jupiter.api.Assertions.*;

class ComputedTest
{
    @Test
    void cachesNullAndInvalidatesLazily()
    {
        var source = signal(1);
        var calls = new AtomicInteger();
        var result = computed(() ->
        {
            calls.incrementAndGet();
            return source.get() == 1 ? null : source.get();
        });
        assertEquals(0, calls.get());
        assertNull(result.get());
        source.set(1);
        assertNull(result.get());
        source.set(2);
        source.set(3);
        assertEquals(1, calls.get());
        assertEquals(3, result.get());
        assertEquals(2, calls.get());
    }

    @Test
    void propagatesWarmCacheDependenciesAndDropsInactiveBranches()
    {
        var left = signal(2);
        var right = signal(5);
        var chooseLeft = signal(true);
        var innerCalls = new AtomicInteger();
        var outerCalls = new AtomicInteger();
        var inner = computed(() ->
        {
            innerCalls.incrementAndGet();
            return chooseLeft.get() ? left.get() : right.get();
        });
        var outer = computed(() ->
        {
            outerCalls.incrementAndGet();
            return inner.get() + inner.get();
        });
        assertEquals(2, inner.get());
        assertEquals(4, outer.get());
        var seen = new ArrayList<Integer>();
        try (var effect = Effect.create(() -> seen.add(outer.get())))
        {
            right.set(6);
            left.set(3);
            chooseLeft.set(false);
            left.set(4);
            right.set(7);
            assertEquals(List.of(4, 6, 12, 14), seen);
            assertEquals(4, innerCalls.get());
            assertEquals(4, outerCalls.get());
        }
        right.set(8);
        assertEquals(4, outerCalls.get());
        assertEquals(16, outer.get());
    }

    @Test
    void retriesFailedCalculationsWithoutLeakingTracking()
    {
        var ready = signal(false);
        var result = computed(() ->
        {
            if (!ready.get())
            {
                throw new IllegalStateException("Not ready");
            }
            return 1;
        });
        var seen = new ArrayList<Integer>();
        try (var effect = Effect.create(() ->
        {
            try
            {
                seen.add(result.get());
            }
            catch (IllegalStateException error)
            {
                seen.add(0);
            }
        }))
        {
            ready.set(true);
            assertEquals(List.of(0, 1), seen);
        }
    }
}
