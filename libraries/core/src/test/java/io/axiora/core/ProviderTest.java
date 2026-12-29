/*
 * Axiora | ProviderTest.java
 * Tests interface providers, component lifetimes, and overrides in nested templates.
 */

package io.axiora.core;

import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import io.axiora.template.TemplateCompiler;
import org.junit.jupiter.api.Test;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class ProviderTest
{
    public interface Store
    {
        Signal<Integer> count();
    }

    @Injectable
    public static class Shared implements Store
    {
        private final Signal<Integer> value = signal(1);

        @Override
        public Signal<Integer> count()
        {
            return value;
        }
    }

    @Injectable
    public static class Local extends Shared
    {
        public Local()
        {
            count().set(10);
        }
    }

    @Injectable
    public record Reader(Store store)
    {
    }

    @Component(selector = "test-root", templateUrl = "parent.html",
            providers = @Provider(provide = Store.class, useClass = Shared.class),
            imports =
            {
                Panel.class,
                Label.class
            })
    public static class Root
    {
        public final Signal<Boolean> visible = signal(true);
        final Store store;

        public Root(Store store)
        {
            this.store = store;
        }
    }

    @Component(selector = "test-panel", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = Store.class, useClass = Local.class),
                @Provider(provide = Reader.class)
            },
            imports = Label.class)
    public static class Panel
    {
        public final Signal<Integer> count;

        public Panel(Reader reader)
        {
            count = reader.store().count();
        }
    }

    @Component(selector = "test-label", templateUrl = "child.html")
    public static class Label
    {
        public final Signal<Integer> count;

        public Label(Store store)
        {
            count = store.count();
        }
    }

    @Test
    void isolatesSiblingsAndSharesTheClosestProviderWithDescendants() throws Exception
    {
        var injector = Injector.forRoot(Root.class);
        var root = injector.construct(Root.class);
        String panel = TemplateCompiler.normalize("""
                <span>{{count()}}</span><test-label></test-label>
                """, Map.of("test-label", "<b>{{count()}}</b>"));
        String html = TemplateCompiler.normalize("""
                <root>
                    <test-label></test-label>
                    <test-panel *axIf="visible()"></test-panel>
                    <test-panel></test-panel>
                </root>
                """, Map.of("test-panel", panel, "test-label", "<b>{{count()}}</b>"));
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
        try (var binder = new DomBinder(doc, doc.getDocumentElement(), root, injector))
        {
            var labels = doc.getElementsByTagName("b");
            root.store.count().set(5);
            assertEquals("5", labels.item(0).getTextContent());
            assertEquals("10", labels.item(1).getTextContent());
            assertEquals("10", labels.item(2).getTextContent());
            assertEquals("10", doc.getElementsByTagName("span").item(0).getTextContent());
            root.visible.set(false);
            assertEquals(2, labels.getLength());
            root.visible.set(true);
            assertEquals("10", labels.item(1).getTextContent());
        }
    }

    @Test
    void allocatesOneLocalInstancePerMount()
    {
        var root = Injector.forRoot(Root.class);
        var first = root.mount(Panel.class);
        var second = root.mount(Panel.class);
        first.instance().count.set(42);
        assertEquals(42, first.injector().createComponent(Label.class).count.get());
        assertEquals(10, second.instance().count.get());
        assertEquals(1, root.get(Store.class).count().get());
        assertSame(first.injector().get(Store.class), first.injector().get(Reader.class).store());
        assertNotSame(first.injector().get(Reader.class), second.injector().get(Reader.class));
    }

    @Component(selector = "bad-type", templateUrl = "parent.html",
            providers = @Provider(provide = Store.class, useClass = Reader.class))
    public static class BadType
    {
    }

    @Component(selector = "duplicate", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = Store.class, useClass = Shared.class),
                @Provider(provide = Store.class, useClass = Local.class)
            })
    public static class Duplicate
    {
    }

    @Test
    void rejectsMissingIncompatibleAndDuplicateProviders()
    {
        assertThrows(IllegalArgumentException.class, () -> new Injector().get(Store.class));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(BadType.class));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Duplicate.class));
    }
}
