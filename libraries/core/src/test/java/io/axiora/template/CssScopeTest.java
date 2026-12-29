/*
 * Axiora | CssScopeTest.java
 * Verifies selector boundaries, host styling, and nested CSS rules.
 */

package io.axiora.template;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CssScopeTest
{
    private static final String SCOPE = "[data-ax-scope=\"c1\"]";
    private static final String HOST = "[data-ax-host=\"c1\"]";

    @Test
    void scopesSelectorListsAndPreservesQuotedDelimiters()
    {
        String body = "{content: '};{'; background: url('a,b');}";
        String css = "/* } */ .item:hover, a[title='x, y'] > span:is(.a, .b)::after " + body;
        String expected = "/* } */ .item" + SCOPE + ":hover, a[title='x, y']" + SCOPE
                + " > span" + SCOPE + ":is(.a, .b)::after " + body;
        assertEquals(expected, CssScope.apply(css, "c1"));
    }

    @Test
    void scopesHostsAndNestedGroupsButKeepsKeyframeSteps()
    {
        String animation = "@keyframes fade {from {opacity:0} to {opacity:1}}";
        String css = ":host{} @media (min-width: 1px) {@supports (display:grid) {"
                + ":host(.active) > button, /* label */ .label {color:red}}}" + animation;
        String expected = HOST + "{} @media (min-width: 1px) {@supports (display:grid) {"
                + HOST + ":is(.active) > button" + SCOPE + ", /* label */ .label" + SCOPE
                + " {color:red}}}" + animation;
        assertEquals(expected, CssScope.apply(css, "c1"));
    }

    @Test
    void keepsInlineStylesLocalAndPreservesRawText()
    {
        String html = TemplateCompiler.normalize(
                "<style>p{color:red}</style><textarea><p></textarea><input/>",
                Map.of(), "c1", Map.of());
        assertTrue(html.contains("p" + SCOPE + "{color:red}"));
        assertTrue(html.contains("><p></textarea>"));
        assertTrue(html.endsWith("<input data-ax-scope=\"c1\"/>"));
    }

    @Test
    void rejectsUnscopedImportsAndInvalidHostConditions()
    {
        assertThrows(IllegalArgumentException.class, () -> CssScope.apply("@import 'theme.css';", "c1"));
        assertThrows(IllegalArgumentException.class, () -> CssScope.apply(":host(.a,.b){}", "c1"));
    }
}
