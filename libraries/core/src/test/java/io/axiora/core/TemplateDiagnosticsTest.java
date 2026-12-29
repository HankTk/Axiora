/*
 * Axiora | TemplateDiagnosticsTest.java
 * Verifies original resource coordinates across includes and reactive updates.
 */

package io.axiora.core;

import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import org.junit.jupiter.api.Test;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TemplateDiagnosticsTest
{
    @Component(selector = "test-diagnostics", templateUrl = "diagnostics/shell.html")
    public static class Shell
    {
        public final Signal<Boolean> visible = new Signal<>(false);
        final RuntimeException cause = new IllegalStateException("event failure");

        public void fail()
        {
            throw cause;
        }
    }

    @Test
    void reportsOriginalFragmentPositionsForClicksAndConditionalBindings() throws Exception
    {
        var errors = new ArrayList<ErrorHandler.Failure>();
        var injector = Injector.forRoot(Shell.class, Map.of(ErrorHandler.class, (ErrorHandler) errors::add));
        var shell = new Shell();
        var page = ComponentLoader.load(Shell.class);
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(page.html().getBytes(StandardCharsets.UTF_8)));
        try (injector; var binder = new DomBinder(doc, doc.getDocumentElement(), shell, injector))
        {
            var event = ((DocumentEvent) doc).createEvent("Event");
            event.initEvent("click", true, true);
            ((EventTarget) doc.getElementsByTagName("button").item(0)).dispatchEvent(event);
            shell.visible.set(true);
            assertEquals(2, errors.size());
            assertEquals("/io/axiora/core/diagnostics/fragment.html:3:3", errors.getFirst().location());
            assertSame(shell.cause, errors.getFirst().cause());
            assertEquals("diagnostics/shell.html", errors.getLast().template());
            assertEquals("/io/axiora/core/diagnostics/fragment.html:4:3", errors.getLast().location());
            assertTrue(errors.getLast().cause().getMessage().contains("missing"));
        }
    }

    @Test
    void missingIncludeIdentifiesTheCallingResource()
    {
        var failure = assertThrows(IllegalArgumentException.class, () -> TemplateLoader.load(
                "parts/root.html", "", name -> name.equals("parts/root.html")
                        ? "<div>\n    <!-- ax-include absent.html -->\n</div>" : null));
        assertTrue(failure.getMessage().contains("parts/root.html:2:5"));
        assertTrue(failure.getMessage().contains("parts/absent.html"));
    }
}
