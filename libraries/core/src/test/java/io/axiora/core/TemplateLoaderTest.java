/*
 * Axiora | TemplateLoaderTest.java
 * Tests fragment expansion, stylesheet order, and path validation.
 */

package io.axiora.core;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemplateLoaderTest
{
    @Test
    void expandsRelativeFragmentsAndPreservesBindings()
    {
        var files = Map.of(
                "app.html", "  <!-- ax-include parts/list.html -->",
                "parts/list.html", "<!-- ax-include row.html -->\n<!-- ax-include row.html -->",
                "parts/row.html", "<li>{{ $index }}</li>\n");
        assertEquals("  <li>{{ $index }}</li>\n  <li>{{ $index }}</li>",
                TemplateLoader.load("app.html", "", files::get).html());
    }

    @Test
    void loadsSharedStylesFirstAndNestedStylesOnce()
    {
        var files = Map.of(
                "app.html", "<!-- ax-include parts/list.html -->\n<!-- ax-include parts/list.html -->",
                "shared.css", "body {}",
                "parts/list.html", "<!-- ax-include row.html -->",
                "parts/list.css", ".list {}",
                "parts/row.html", "<li></li>",
                "parts/row.css", ".row {}");
        assertEquals("body {}\n.list {}\n.row {}\n",
                TemplateLoader.load("app.html", "shared.css", files::get).css());
        assertThrows(IllegalArgumentException.class,
                () -> TemplateLoader.load("app.html", "missing.css", files::get));
    }

    @Test
    void rejectsCyclesAndParentPaths()
    {
        assertThrows(IllegalArgumentException.class,
                () -> TemplateLoader.load("app.html", "", name -> "<!-- ax-include app.html -->"));
        assertThrows(IllegalArgumentException.class,
                () -> TemplateLoader.load("app.html", "", name -> "<!-- ax-include ../other.html -->"));
    }
}
