/*
 * Axiora | SignalsTest.java
 * Tests change notifications and dynamic signal dependencies.
 */

package io.axiora.reactive;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static io.axiora.reactive.Signals.*;

class SignalsTest
{
    @Test
    void tracksDependenciesAndComputedReads()
    {
        Signal<Integer> count = signal(2);
        Signal<Integer> unrelated = signal(0);
        Computed<Integer> doubled = computed(() -> count.get() * 2);
        List<Integer> observed = new ArrayList<>();

        try (Effect effect = Effect.create(() -> observed.add(doubled.get())))
        {
            count.set(3);
            unrelated.set(5);
            count.set(3);
            count.update(n -> n + 1);
            assertEquals(List.of(4, 6, 8), observed);
        }
        count.set(99);
        assertEquals(List.of(4, 6, 8), observed);
    }

    @Test
    void switchesConditionalDependencies()
    {
        Signal<Boolean> chooseFirst = signal(true);
        Signal<String> first = signal("A");
        Signal<String> second = signal("B");
        List<String> values = new ArrayList<>();
        try (Effect effect = Effect.create(() ->
                values.add(chooseFirst.get() ? first.get() : second.get())))
        {
            second.set("C");
            chooseFirst.set(false);
            first.set("D");
            second.set("E");
            assertEquals(List.of("A", "C", "E"), values);
        }
    }
}
