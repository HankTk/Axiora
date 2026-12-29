/*
 * Axiora | LifecycleTest.java
 * Exercises input ordering, structural remounts, ownership, and failure isolation.
 */

package io.axiora.core;

import io.axiora.reactive.Effect;
import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class LifecycleTest
{
    @Injectable
    public static class Shared implements AutoCloseable
    {
        final List<String> log = new ArrayList<>();
        final Signal<Integer> tick = signal(0);
        int updates;
        boolean failInit;
        boolean failDestroy;

        @Override
        public void close()
        {
            log.add("shared");
        }
    }

    @Injectable
    public static class Local implements OnDestroy
    {
        final Shared shared;

        public Local(Shared shared, DestroyRef lifetime)
        {
            this.shared = shared;
            var effect = Effect.create(() ->
            {
                shared.tick.get();
                shared.updates++;
            });
            lifetime.onDestroy(effect::close);
        }

        @Override
        public void onDestroy()
        {
            shared.log.add("local");
        }
    }

    @Component(selector = "life-root", templateUrl = "root.html", imports = Child.class)
    public static class Root implements OnInit, AfterViewInit, OnDestroy
    {
        public final Signal<Boolean> visible = signal(true);
        public final Signal<Integer> number = signal(0);
        public final Signal<List<Integer>> rows = signal(List.of(1, 2));
        final Shared shared;

        public Root(Shared shared)
        {
            this.shared = shared;
        }

        @Override
        public void onInit()
        {
            shared.log.add("root init");
        }

        @Override
        public void afterViewInit()
        {
            shared.log.add("root ready");
        }

        @Override
        public void onDestroy()
        {
            shared.log.add("root destroy");
        }
    }

    @Component(selector = "life-child", templateUrl = "child.html", providers = @Provider(provide = Local.class))
    public static class Child implements OnChanges, OnInit, AfterViewInit, OnDestroy
    {
        @Input
        public final Signal<Integer> value = signal(0);
        @Input
        public final Signal<String> label = signal("");
        private final Shared shared;

        public Child(Local local)
        {
            shared = local.shared;
        }

        @Override
        public void onChanges()
        {
            shared.log.add(label.get() + value.get());
        }

        @Override
        public void onInit()
        {
            shared.log.add("init");
            if (shared.failInit)
            {
                throw new IllegalStateException("init failed");
            }
        }

        @Override
        public void afterViewInit()
        {
            shared.log.add("ready");
        }

        public void fail()
        {
            throw new IllegalArgumentException("click failed");
        }

        @Override
        public void onDestroy()
        {
            shared.log.add("destroy");
            if (shared.failDestroy)
            {
                throw new IllegalStateException("destroy failed");
            }
        }
    }

    private final List<ErrorHandler.Failure> errors = new ArrayList<>();
    private final Injector injector = Injector.forRoot(Root.class, Map.of(ErrorHandler.class, (ErrorHandler) errors::add));
    private final Shared shared = injector.get(Shared.class);
    private final Root root = new Root(shared);

    private Document document(String directive) throws Exception
    {
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        var host = doc.createElement("root");
        doc.appendChild(host);
        var child = doc.createElement("life-child");
        host.appendChild(child);
        boolean loop = directive.equals("for");
        child.setAttribute("data-ax-" + directive, loop ? "let item of rows()" : "visible()");
        child.setAttribute("data-ax-prop-value", loop ? "item" : "number()");
        child.setAttribute("label", "n");
        var button = doc.createElement("button");
        button.setAttribute("data-ax-on-click", "fail()");
        button.setTextContent("{{value()}}");
        child.appendChild(button);
        return doc;
    }

    @Test
    void ordersHooksAndReleasesOnlyOwnedResources() throws Exception
    {
        var doc = document("if");
        var binder = new DomBinder(doc, doc.getDocumentElement(), root, injector);
        assertEquals(List.of("root init", "n0", "init", "ready", "root ready"), shared.log);
        root.number.set(3);
        assertEquals("n3", shared.log.getLast());
        root.visible.set(false);
        root.number.set(4);
        shared.tick.set(1);
        assertEquals(1, shared.updates);
        assertEquals("local", shared.log.getLast());
        root.visible.set(true);
        assertEquals("4", doc.getDocumentElement().getTextContent());
        binder.close();
        binder.close();
        shared.tick.set(2);
        assertEquals(2, shared.updates);
        assertSame(shared, injector.get(Shared.class));
        injector.close();
        injector.close();
        assertEquals(List.of("root init", "n0", "init", "ready", "root ready", "n3", "destroy",
                "local", "n4", "init", "ready", "destroy", "local", "root destroy", "shared"), shared.log);
        assertTrue(errors.isEmpty());
    }

    @Test
    void continuesAfterThrowingDestroyHooks() throws Exception
    {
        shared.failDestroy = true;
        var doc = document("for");
        try (injector; var binder = new DomBinder(doc, doc.getDocumentElement(), root, injector))
        {
            root.rows.set(List.of());
            assertEquals(2, errors.size());
            assertEquals(2, java.util.Collections.frequency(shared.log, "local"));
            shared.tick.set(1);
            assertEquals(2, shared.updates);
        }
        assertEquals("shared", shared.log.getLast());
    }

    @Test
    void rollsBackInitialFailureAndPreservesCause() throws Exception
    {
        shared.failInit = true;
        var doc = document("if");
        try (injector)
        {
            var error = assertThrows(IllegalStateException.class,
                    () -> new DomBinder(doc, doc.getDocumentElement(), root, injector));
            assertEquals(1, errors.size());
            assertSame(error, errors.getFirst().cause());
            assertEquals(Child.class, errors.getFirst().component());
            assertEquals("onInit", errors.getFirst().operation());
            assertEquals(List.of("root init", "n0", "init", "destroy", "local", "root destroy"), shared.log);
            shared.tick.set(1);
            assertEquals(1, shared.updates);
        }
    }

    @Test
    void retriesFailedDynamicMountAndRemovesEventListeners() throws Exception
    {
        root.visible.set(false);
        var doc = document("if");
        try (injector; var binder = new DomBinder(doc, doc.getDocumentElement(), root, injector))
        {
            shared.failInit = true;
            root.visible.set(true);
            assertEquals(0, doc.getElementsByTagName("life-child").getLength());
            shared.failInit = false;
            root.visible.set(false);
            root.visible.set(true);
            var target = (EventTarget) doc.getElementsByTagName("button").item(0);
            var click = ((DocumentEvent) doc).createEvent("Event");
            click.initEvent("click", true, true);
            target.dispatchEvent(click);
            root.visible.set(false);
            target.dispatchEvent(click);
            assertEquals(2, errors.size());
            assertEquals("event click", errors.getLast().operation());
            assertEquals("click failed", errors.getLast().cause().getMessage());
        }
    }

    @Component(selector = "bad-root", templateUrl = "parent.html", imports = Missing.class)
    public static class BadRoot
    {
    }

    @Component(selector = "bad-child", templateUrl = "missing-template.html")
    public static class Missing
    {
    }

    @Test
    void reportsTheFailingChildTemplateOnce()
    {
        try (injector)
        {
            var failure = assertThrows(IllegalArgumentException.class, () -> ComponentLoader.load(BadRoot.class, injector));
            assertEquals(1, errors.size());
            assertSame(failure, errors.getFirst().cause());
            assertEquals("template", errors.getFirst().operation());
            assertEquals(Missing.class, errors.getFirst().component());
            assertEquals("missing-template.html", errors.getFirst().template());
        }
    }

    @Test
    void bindingFailureRollsBackChildAndItsEffect() throws Exception
    {
        var doc = document("if");
        doc.getElementsByTagName("button").item(0).setTextContent("{{missing()}}");
        try (injector)
        {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> new DomBinder(doc, doc.getDocumentElement(), root, injector));
            assertSame(error, errors.getFirst().cause());
            assertEquals("binding", errors.getFirst().operation());
            assertEquals(Child.class, errors.getFirst().component());
            assertFalse(shared.log.contains("ready"));
            assertTrue(shared.log.contains("local"));
            shared.tick.set(9);
            assertEquals(1, shared.updates);
        }
    }

    @Test
    void closingParentReleasesChildButLeavesPrebuiltValuesOpen()
    {
        var borrowed = new Shared();
        try (injector; var owner = Injector.forRoot(Root.class, Map.of(Shared.class, borrowed)))
        {
            owner.createComponent(Child.class);
        }
        assertEquals(List.of("destroy", "local"), borrowed.log);
    }

    @Component(selector = "broken-child", templateUrl = "child.html", providers = @Provider(provide = Local.class))
    public static class Broken
    {
        public Broken(Local local)
        {
            throw new IllegalStateException("constructor failed");
        }
    }

    @Test
    void failedConstructorReleasesAlreadyCreatedProviders()
    {
        try (injector)
        {
            assertThrows(IllegalStateException.class, () -> injector.mount(Broken.class));
            assertEquals(List.of("local"), shared.log);
            shared.tick.set(1);
            assertEquals(1, shared.updates);
        }
    }
}
