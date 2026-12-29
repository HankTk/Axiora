/*
 * Axiora | KeyedRowsTest.java
 * Checks DOM identity, row bindings, and component lifetimes across list updates.
 */

package io.axiora.template;

import io.axiora.core.*;
import io.axiora.reactive.Signal;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.IntStream;

import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class KeyedRowsTest
{
    public record Item(int id, String name)
    {
    }

    @Injectable
    public static class Counts
    {
        int created;
        int destroyed;
    }

    @Component(selector = "test-row", templateUrl = "row.html")
    public static class Row implements OnDestroy
    {
        @Input
        public final Signal<Item> item = signal(null);
        private final Counts counts;

        public Row(Counts counts)
        {
            this.counts = counts;
            counts.created++;
        }

        @Override
        public void onDestroy()
        {
            counts.destroyed++;
        }
    }

    @Component(selector = "test-list", templateUrl = "list.html", imports = Row.class)
    public static class Model
    {
        public final Signal<List<Item>> items = signal(List.of());
        String selected;

        public void select(Item item, int index)
        {
            selected = item.name() + index;
        }
    }

    private final Model model = new Model();
    private final List<ErrorHandler.Failure> errors = new ArrayList<>();
    private final Injector injector = Injector.forRoot(Model.class, Map.of(ErrorHandler.class, (ErrorHandler) errors::add));
    private final Counts counts = injector.get(Counts.class);

    private Document document() throws Exception
    {
        String html = TemplateCompiler.normalize("""
                <root><div *axFor="let item of items(); track item.id">
                <test-row [item]="item"></test-row>
                <button (click)="select(item, $index)">{{$index}}</button>
                </div></root>
                """, Map.of("test-row", "<span>{{item().name}}</span>"));
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void appendsOnlyOneRowToOneThousand() throws Exception
    {
        var doc = document();
        var items = IntStream.range(0, 1001).mapToObj(i -> new Item(i, "Row" + i)).toList();
        model.items.set(items.subList(0, 1000));
        try (injector; var binder = new DomBinder(doc, doc.getDocumentElement(), model, injector))
        {
            var nodes = doc.getElementsByTagName("div");
            var middle = nodes.item(500);
            assertEquals(1000, counts.created);
            model.items.set(items);
            assertSame(middle, nodes.item(500));
            assertEquals(1001, nodes.getLength());
            assertEquals(1001, counts.created);
            assertEquals(0, counts.destroyed);
            assertTrue(errors.isEmpty());
        }
        assertEquals(1001, counts.destroyed);
    }

    @Test
    void movesRowsAndRefreshesInputsIndicesAndEvents() throws Exception
    {
        var doc = document();
        var a = new Item(1, "A");
        var b = new Item(2, "B");
        model.items.set(List.of(a, b));
        try (injector; var binder = new DomBinder(doc, doc.getDocumentElement(), model, injector))
        {
            var buttons = doc.getElementsByTagName("button");
            var second = buttons.item(1);
            model.items.set(List.of(new Item(2, "Updated"), new Item(3, "C"), a));
            assertSame(second, buttons.item(0));
            assertEquals("Updated", doc.getElementsByTagName("span").item(0).getTextContent());
            assertEquals("2", buttons.item(2).getTextContent());
            var event = ((DocumentEvent) doc).createEvent("Event");
            event.initEvent("click", true, true);
            ((EventTarget) second).dispatchEvent(event);
            assertEquals("Updated0", model.selected);
            assertEquals(3, counts.created);
            assertEquals(0, counts.destroyed);
            model.items.set(List.of(a));
            assertEquals(2, counts.destroyed);
            assertEquals("0", buttons.item(0).getTextContent());
            model.items.set(null);
            assertEquals(3, counts.destroyed);
            assertTrue(errors.isEmpty());
        }
    }

    @Test
    void rejectsDuplicatesBeforeMutatingAndRecovers() throws Exception
    {
        var doc = document();
        var a = new Item(1, "A");
        model.items.set(List.of(a));
        try (injector; var binder = new DomBinder(doc, doc.getDocumentElement(), model, injector))
        {
            var original = doc.getElementsByTagName("span").item(0);
            model.items.set(List.of(new Item(1, "Other"), a));
            assertEquals(1, errors.size());
            assertTrue(errors.getFirst().cause().getMessage().contains("Duplicate axFor key 1"));
            assertEquals("A", original.getTextContent());
            model.items.set(List.of(new Item(1, "B")));
            assertEquals("B", original.getTextContent());
            assertEquals(1, counts.created);
        }
    }
}
