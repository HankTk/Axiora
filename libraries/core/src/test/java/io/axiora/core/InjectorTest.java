/*
 * Axiora | InjectorTest.java
 * Verifies constructor injection across nested services and component lifetimes.
 */

package io.axiora.core;

import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import org.junit.jupiter.api.Test;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class InjectorTest
{
    @Injectable
    public static class Store
    {
        final Signal<Integer> count = signal(0);
    }

    @Injectable
    public static class CounterService
    {
        final Store store;

        public CounterService(Store store)
        {
            this.store = store;
        }
    }

    @Component(selector = "test-root", templateUrl = "parent.html", imports = Counter.class)
    public static class Root
    {
        public final Signal<Boolean> visible = signal(true);
        final Store store;

        public Root(Store store)
        {
            this.store = store;
        }
    }

    @Component(selector = "test-counter", templateUrl = "child.html")
    public static class Counter
    {
        public final Signal<Integer> count;

        public Counter(CounterService service)
        {
            count = service.store.count;
        }

        public void increment()
        {
            count.update(value -> value + 1);
        }
    }

    @Test
    void sharesDependenciesAcrossTheTreeAndRemounts() throws Exception
    {
        var injector = new Injector();
        var root = injector.createComponent(Root.class);
        var html = ComponentLoader.load(Root.class).html();
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
        try (var binder = new DomBinder(doc, doc.getDocumentElement(), root, injector))
        {
            var buttons = doc.getElementsByTagName("button");
            root.store.count.set(7);
            assertEquals("7", buttons.item(0).getTextContent());
            assertEquals("7", buttons.item(1).getTextContent());
            root.visible.set(false);
            root.store.count.set(9);
            root.visible.set(true);
            assertEquals("9", buttons.item(1).getTextContent());
        }
        assertSame(injector.get(CounterService.class), injector.get(CounterService.class));
        assertNotSame(root.store, new Injector().get(Store.class));
    }

    @Injectable
    public record First(Second second)
    {
    }

    @Injectable
    public record Second(First first)
    {
    }

    @Injectable
    public record Invalid(String missing)
    {
    }

    @Test
    void reportsCyclesAndMissingServicesWithoutPoisoningTheInjector()
    {
        var injector = new Injector();
        var cycle = assertThrows(IllegalArgumentException.class, () -> injector.get(First.class));
        assertTrue(cycle.getMessage().contains("First -> Second -> First"));
        var missing = assertThrows(IllegalArgumentException.class, () -> injector.get(Invalid.class));
        assertTrue(missing.getMessage().contains("Missing @Injectable: java.lang.String"));
        assertNotNull(injector.get(Store.class));
    }
}
