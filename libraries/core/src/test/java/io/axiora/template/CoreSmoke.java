/*
 * Axiora | CoreSmoke.java
 * Checks reactive updates and subscription cleanup using the W3C DOM.
 */

package io.axiora.template;

import io.axiora.reactive.*;
import org.w3c.dom.*;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.Event;
import org.w3c.dom.events.EventTarget;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import static io.axiora.reactive.Signals.*;

/** Dependency-free smoke test for core signal, template and DOM behavior. */
public final class CoreSmoke
{
    public record User(String name)
    {
    }

    public static class Controller
    {
        public final Signal<Integer> count = signal(0);
        public final Computed<Integer> doubled = computed(() -> count.get() * 2);
        public final Signal<List<User>> users = signal(List.of(new User("Alex"), new User("Sam")));

        public void increment()
        {
            count.update(n -> n + 1);
        }
        public void remove(User user)
        {
            users.update(items -> items.stream().filter(item -> !item.equals(user)).toList());
        }
        public void clear()
        {
            users.set(List.of());
        }
    }

    public static void main(String[] args) throws Exception
    {
        verify();
        System.out.println("PASS: template normalization, Signal/Computed, interpolation, property binding, axIf, axFor, Java DOM events, cleanup");
    }

    public static void verify() throws Exception
    {
        String normalized = TemplateCompiler.normalize("""
                <root>
                  <button (click)="increment()" [disabled]="count() &gt;= 3">Count: {{count()}}</button>
                  <result>{{doubled()}}</result>
                  <notice *axIf="count() &gt; 1">Visible</notice>
                  <row *axFor="let user of users()">
                    <name>{{user.name}}</name><del (click)="remove(user)">Delete</del>
                  </row>
                  <empty *axIf="users().isEmpty()">Empty</empty>
                </root>
                """);
        check(normalized.contains("data-ax-on-click=\"increment()\""), "event normalization");
        check(normalized.contains("data-ax-prop-disabled=\"count() &gt;= 3\""), "property normalization");
        check(TemplateCompiler.normalize("<x title=\"(click)='ignored'\" *axIf=\"true\"/>")
                .equals("<x title=\"(click)='ignored'\" data-ax-if=\"true\"/>"), "quoted contents preserved");

        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(normalized.getBytes(StandardCharsets.UTF_8)));
        Controller controller = new Controller();
        try (DomBinder binder = new DomBinder(document, document.getDocumentElement(), controller))
        {
            Element button = (Element) document.getElementsByTagName("button").item(0);
            check(button.getTextContent().equals("Count: 0"), "initial interpolation");
            check(document.getElementsByTagName("row").getLength() == 2, "initial for loop");
            check(document.getElementsByTagName("notice").getLength() == 0, "initial if condition");
            dispatch(document, button, "click");
            dispatch(document, button, "click");
            check(button.getTextContent().equals("Count: 2"), "click updates signal");
            check(document.getElementsByTagName("result").item(0).getTextContent().equals("4"), "computed");
            check(document.getElementsByTagName("notice").getLength() == 1, "render condition");
            dispatch(document, button, "click");
            check(button.hasAttribute("disabled"), "disabled attribute");
            dispatch(document, document.getElementsByTagName("del").item(0), "click");
            check(document.getElementsByTagName("row").getLength() == 1, "remove row");
            check(document.getElementsByTagName("name").item(0).getTextContent().equals("Sam"), "loop context");
            dispatch(document, document.getElementsByTagName("del").item(0), "click");
            check(document.getElementsByTagName("row").getLength() == 0, "empty rows");
            check(document.getElementsByTagName("empty").getLength() == 1, "empty condition");
        }

        // Effects with conditional dependencies should detach cleanly.
        Signal<Boolean> useA = signal(true);
        Signal<Integer> a = signal(1), b = signal(2);
        List<Integer> reads = new ArrayList<>();
        try (Effect effect = Effect.create(() -> reads.add(useA.get() ? a.get() : b.get())))
        {
            b.set(3);
            useA.set(false);
            a.set(4);
            b.set(5);
        }
        b.set(6);
        check(reads.equals(List.of(1, 3, 5)), "effect dependencies and disposal");
    }

    private static void dispatch(Document document, Node node, String type)
    {
        Event event = ((DocumentEvent) document).createEvent("Event");
        event.initEvent(type, true, true);
        ((EventTarget) node).dispatchEvent(event);
    }

    private static void check(boolean result, String message)
    {
        if (!result)
        {
            throw new AssertionError(message);
        }
    }
}
