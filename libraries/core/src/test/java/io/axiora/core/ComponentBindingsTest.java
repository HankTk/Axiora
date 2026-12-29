/*
 * Axiora | ComponentBindingsTest.java
 * Tests reactive inputs, output payloads, loop contexts, and binding cleanup.
 */

package io.axiora.core;

import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import io.axiora.template.TemplateCompiler;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class ComponentBindingsTest
{
    @Component(selector = "test-parent", templateUrl = "parent.html", imports = Child.class)
    public static class Parent
    {
        public final Signal<Integer> count = signal(3);
        public final Signal<Boolean> visible = signal(true);
        public final Signal<List<Integer>> items = signal(List.of(7, 8));
        public int index = -1;
        public Child current;

        public void accept(Integer value)
        {
            count.set(value);
        }

        public void select(int row, Child child)
        {
            index = row;
            current = child;
        }
    }

    @Component(selector = "test-child", templateUrl = "child.html")
    public static class Child
    {
        @Input("initialValue")
        public final Signal<Integer> value = signal(0);

        @Input
        public final Signal<String> label = signal("default");

        @Output("initialValueChange")
        public final EventEmitter<Integer> valueChange = new EventEmitter<>();

        @Output("selected")
        public final EventEmitter<Child> selection = new EventEmitter<>();

        public void send()
        {
            selection.emit(this);
            valueChange.emit(value.get() + 1);
        }
    }

    private Document document(String host) throws Exception
    {
        String child = TemplateCompiler.normalize("""
                <button (click)="send()">{{label()}}={{value()}}</button>
                """);
        String html = TemplateCompiler.normalize("<root>" + host + "</root>", Map.of("test-child", child));
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
    }

    private void click(Document doc, int index)
    {
        var event = ((DocumentEvent) doc).createEvent("Event");
        event.initEvent("click", true, true);
        ((EventTarget) doc.getElementsByTagName("button").item(index)).dispatchEvent(event);
    }

    @Test
    void updatesBothWaysAndDisposesRemovedChildren() throws Exception
    {
        var doc = document("""
                <test-child *axIf="visible()" [initialValue]="count()" label="Count"
                    (initialValueChange)="accept($event)" (selected)="select(0, $event)"></test-child>
                """);
        Parent parent = new Parent();
        Child last;
        try (var binder = new DomBinder(doc, doc.getDocumentElement(), parent))
        {
            var buttons = doc.getElementsByTagName("button");
            assertEquals("Count=3", buttons.item(0).getTextContent());
            parent.count.set(5);
            assertEquals("Count=5", buttons.item(0).getTextContent());
            click(doc, 0);
            assertEquals(6, parent.count.get());
            assertEquals("Count=6", buttons.item(0).getTextContent());
            Child removed = parent.current;
            parent.visible.set(false);
            removed.valueChange.emit(99);
            assertEquals(6, parent.count.get());
            parent.count.set(12);
            assertEquals(6, removed.value.get());
            parent.visible.set(true);
            click(doc, 0);
            last = parent.current;
            assertNotSame(removed, last);
            assertEquals(13, parent.count.get());
            last.valueChange.emit(null);
            assertNull(parent.count.get());
            assertEquals("Count=", buttons.item(0).getTextContent());
        }
        last.valueChange.emit(42);
        assertNull(parent.count.get());
    }

    @Test
    void preservesLoopLocalsForInputsAndOutputs() throws Exception
    {
        var doc = document("""
                <test-child *axFor="let item of items()" [initialValue]="item" label="Row {{ $index }}"
                    (selected)="select($index, $event)"></test-child>
                """);
        Parent parent = new Parent();
        try (var binder = new DomBinder(doc, doc.getDocumentElement(), parent))
        {
            assertEquals("Row 1=8", doc.getElementsByTagName("button").item(1).getTextContent());
            click(doc, 1);
            assertEquals(1, parent.index);
            assertEquals(8, parent.current.value.get());
            parent.items.set(List.of(42));
            click(doc, 0);
            assertEquals(0, parent.index);
            assertEquals(42, parent.current.value.get());
        }
    }

    @Test
    void shorthandTracksParentAndUnsubscribesOnRemoval() throws Exception
    {
        var doc = document("""
                <test-child *axIf="visible()" [(initialValue)]="count"
                    (selected)="select(0, $event)"></test-child>
                <test-child [(initialValue)]="count"></test-child>
                """);
        Parent parent = new Parent();
        try (var binder = new DomBinder(doc, doc.getDocumentElement(), parent))
        {
            var buttons = doc.getElementsByTagName("button");
            assertEquals("default=3", buttons.item(0).getTextContent());
            parent.count.set(7);
            assertEquals("default=7", buttons.item(0).getTextContent());
            click(doc, 0);
            assertEquals(8, parent.count.get());
            assertEquals("default=8", buttons.item(1).getTextContent());
            Child removed = parent.current;
            parent.visible.set(false);
            removed.valueChange.emit(90);
            assertEquals(8, parent.count.get());
            click(doc, 0);
            assertEquals(9, parent.count.get());
            assertEquals(8, removed.value.get());
        }
    }

    @Test
    void shorthandRequiresAWritableSignalAndMatchingOutput() throws Exception
    {
        for (String binding : List.of("[(initialValue)]='count()'", "[(initialValue)]='index'",
                "[(label)]='count'"))
        {
            var doc = document("<test-child " + binding + "></test-child>");
            assertThrows(IllegalArgumentException.class,
                    () -> new DomBinder(doc, doc.getDocumentElement(), new Parent()));
        }
    }

    @Test
    void rejectsIncompatibleInputValues() throws Exception
    {
        var doc = document("<test-child [initialValue]=\"'text'\"></test-child>");
        assertThrows(IllegalArgumentException.class,
                () -> new DomBinder(doc, doc.getDocumentElement(), new Parent()));
    }
}
