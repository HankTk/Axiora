/*
 * Axiora | I18nTest.java
 * Verifies per-view translation, interpolation, fallback, and DOM subscription cleanup.
 */

package io.axiora.i18n;

import io.axiora.core.Injector;
import io.axiora.reactive.Signal;
import io.axiora.template.DomBinder;
import io.axiora.template.TemplateCompiler;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class I18nTest
{
    private static final String BASE = "io.axiora.i18n.test";

    public static class Controller
    {
        public final Signal<String> name = signal("Alex");
        public final Signal<List<String>> names = signal(List.of("Sam"));
        public final Signal<Boolean> visible = signal(true);
    }

    @Test
    void fallsBackToEnglishThenSourceWithoutChangingOtherViews()
    {
        var first = I18n.of(BASE, Locale.JAPAN);
        var second = I18n.of(BASE, Locale.ENGLISH);
        assertEquals("ユーザー", first.translate("heading"));
        assertEquals("People", second.translate("heading"));
        assertEquals("Default", first.translate("base.only"));
        assertEquals("missing", first.translate("missing"));
        assertEquals("Source", first.translateOrDefault("missing", "Source"));
        assertEquals("B と A", first.translate("pair", "A", "B"));
        first.setLocale(Locale.FRENCH);
        assertEquals("People", first.translate("heading"));
        assertEquals("Source", I18n.of("absent.bundle", Locale.JAPAN).translateOrDefault("x", "Source"));
    }

    @Test
    void updatesExistingAndNewNodesWithoutInterpretingTranslatedValuesAsHtml() throws Exception
    {
        String source = TemplateCompiler.normalize("""
                <html><body>
                    <h1 i18n="Title|Page heading@@heading">Title</h1>
                    <p i18n="">Hello</p>
                    <span i18n="missing">User: {{name()}}</span>
                    <label>{{ i18n('greeting', name()) }}</label>
                    <small *axIf="visible()" i18n="@@greeting">Hi {{ name() }}</small>
                    <button *axFor="let item of names()" title="Remove {{item}}" i18n-title="action"
                            i18n="pair">{{ item }} + {{ name() }}</button>
                </body></html>
                """);
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8)));
        var html = doc.getDocumentElement();
        var messages = I18n.of(BASE, Locale.ENGLISH);
        var controller = new Controller();
        var injector = Injector.forRoot(Controller.class, Map.of(I18n.class, messages));
        var heading = doc.getElementsByTagName("h1").item(0);
        try (var binder = new DomBinder(doc, html, controller, injector))
        {
            var button = (Element) doc.getElementsByTagName("button").item(0);
            assertEquals("People", heading.getTextContent());
            assertEquals("Sam and Alex", button.getTextContent());
            assertEquals("Remove Sam", button.getAttribute("title"));
            messages.setLocale(Locale.JAPAN);
            assertEquals("ja-JP", html.getAttribute("lang"));
            assertEquals("ユーザー", heading.getTextContent());
            assertEquals("ようこそ", doc.getElementsByTagName("p").item(0).getTextContent());
            assertEquals("Sam を削除", button.getAttribute("title"));
            assertEquals("Alex と Sam", button.getTextContent());
            controller.visible.set(false);
            controller.name.set("<b>Mori</b>");
            controller.visible.set(true);
            assertEquals("User: <b>Mori</b>", doc.getElementsByTagName("span").item(0).getTextContent());
            assertEquals("<b>Mori</b> さん、こんにちは。", doc.getElementsByTagName("label").item(0).getTextContent());
            assertEquals("<b>Mori</b> さん、こんにちは。", doc.getElementsByTagName("small").item(0).getTextContent());
            assertEquals(0, doc.getElementsByTagName("b").getLength());
            controller.names.set(List.of("Taylor"));
            var replacement = (Element) doc.getElementsByTagName("button").item(0);
            assertEquals("Taylor を削除", replacement.getAttribute("title"));
        }
        messages.setLocale(Locale.ENGLISH);
        assertEquals("ユーザー", heading.getTextContent());
        assertEquals("ja-JP", html.getAttribute("lang"));
    }
}
