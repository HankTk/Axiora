/*
 * Axiora | ComponentLoaderTest.java
 * Tests state isolation, remounting, and circular import detection.
 */

package io.axiora.core;

import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class ComponentLoaderTest
{
    @Component(selector = "test-parent", templateUrl = "parent.html", imports = Counter.class)
    public static class Parent
    {
        public final Signal<Boolean> visible = signal(true);
    }

    @Component(selector = "test-counter", templateUrl = "child.html", styleUrl = "child.css")
    public static class Counter
    {
        public final Signal<Integer> count = signal(0);
        public void increment()
        {
            count.update(n -> n + 1);
        }
    }

    @Test
    void eachMountHasIndependentState() throws Exception
    {
        var template = ComponentLoader.load(Parent.class);
        try (var css = Counter.class.getResourceAsStream("child.css"))
        {
            assertNotNull(css);
            String original = new String(css.readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(original.replace("button", "button[data-ax-scope=\"c1\"]").trim(), template.css().trim());
        }
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(template.html().getBytes(StandardCharsets.UTF_8)));
        Parent parent = new Parent();
        try (var binder = new DomBinder(doc, doc.getDocumentElement(), parent))
        {
            var buttons = doc.getElementsByTagName("button");
            assertEquals(2, buttons.getLength());
            var first = (Element) buttons.item(0);
            var second = (Element) buttons.item(1);
            assertEquals("c0", ((Element) first.getParentNode()).getAttribute("data-ax-scope"));
            assertEquals("c1", ((Element) first.getParentNode()).getAttribute("data-ax-host"));
            assertEquals("c1", first.getAttribute("data-ax-scope"));
            assertEquals("c1", second.getAttribute("data-ax-scope"));
            click(doc, first);
            assertEquals("1", first.getTextContent());
            assertEquals("0", second.getTextContent());
            click(doc, second);
            assertEquals("1", second.getTextContent());
            parent.visible.set(false);
            assertEquals(1, buttons.getLength());
            parent.visible.set(true);
            assertEquals("0", buttons.item(1).getTextContent());
            assertEquals("1", first.getTextContent());
        }
    }

    private static void click(Document doc, Element button)
    {
        var event = ((DocumentEvent) doc).createEvent("Event");
        event.initEvent("click", true, true);
        ((EventTarget) button).dispatchEvent(event);
    }

    @Component(selector = "test-global", templateUrl = "child.html", styleUrl = "child.css",
            encapsulation = ViewEncapsulation.NONE)
    public static class Global
    {
    }

    @Test
    void allowsExplicitGlobalStyles()
    {
        var template = ComponentLoader.load(Global.class);
        assertFalse(template.html().contains("data-ax-scope"));
        assertFalse(template.css().contains("data-ax-scope"));
        assertTrue(template.css().contains("color: teal"));
    }

    @Component(selector = "test-styles", templateUrl = "child.html",
            globalStyleUrls =
            {
                "base.css",
                "base.css"
            },
            globalStyleUrl = "child.css")
    public static class Styled
    {
    }

    @Test
    void loadsGlobalStylesInOrderWithoutDuplicates() throws Exception
    {
        try (var base = Styled.class.getResourceAsStream("base.css");
             var theme = Styled.class.getResourceAsStream("child.css"))
        {
            assertNotNull(base);
            assertNotNull(theme);
            String expected = new String(base.readAllBytes(), StandardCharsets.UTF_8) + "\n"
                    + new String(theme.readAllBytes(), StandardCharsets.UTF_8) + "\n";
            assertEquals(expected, ComponentLoader.load(Styled.class).css());
        }
    }

    @Component(selector = "test-scripts", templateUrl = "child.html",
            globalScriptUrls =
            {
                "library.js",
                "setup.js",
                "library.js"
            })
    public static class Scripted
    {
    }

    @Component(selector = "test-missing", templateUrl = "child.html", globalScriptUrls = "missing.js")
    public static class MissingScript
    {
    }

    @Component(selector = "test-container", templateUrl = "child.html", imports = Scripted.class)
    public static class Container
    {
    }

    @Test
    void loadsRootScriptsOnceInDeclarationOrder()
    {
        String scripts = ComponentLoader.load(Scripted.class).scripts();
        assertEquals(2, scripts.lines().filter("<script>"::equals).count());
        assertTrue(scripts.contains("window.testLibrary = true;"));
        assertTrue(scripts.indexOf("library.js") < scripts.indexOf("setup.js"));
        assertTrue(ComponentLoader.load(Parent.class).scripts().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> ComponentLoader.load(MissingScript.class));
        assertThrows(IllegalArgumentException.class, () -> ComponentLoader.load(Container.class));
    }

    @Component(selector = "test-cycle", templateUrl = "parent.html", imports = Cycle.class)
    public static class Cycle
    {
    }

    @Test
    void rejectsCircularImports()
    {
        assertThrows(IllegalArgumentException.class, () -> ComponentLoader.load(Cycle.class));
    }
}
