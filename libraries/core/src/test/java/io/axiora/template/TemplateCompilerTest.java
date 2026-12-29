/*
 * Axiora | TemplateCompilerTest.java
 * Tests attribute normalization and preservation of comments and raw text.
 */

package io.axiora.template;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemplateCompilerTest
{
    @Test
    void normalizesDirectiveNamesNotAttributeValues()
    {
        String html = """
                <button (click)="increment()" [disabled]="count() > 10">+</button>
                <app-counter [(count)]="count"></app-counter>
                <input *axModel="email">
                <input [(axModel)]="name" title="example (click)='x'">
                <li *axFor="let user of users()" *axIf="true">{{user.name}}</li>
                """;
        String expected = """
                <button data-ax-on-click="increment()" data-ax-prop-disabled="count() > 10">+</button>
                <app-counter data-ax-two-way-count="count"></app-counter>
                <input data-ax-model="email">
                <input data-ax-model="name" title="example (click)='x'">
                <li data-ax-for="let user of users()" data-ax-if="true">{{user.name}}</li>
                """;
        assertEquals(expected, TemplateCompiler.normalize(html));
    }

    @Test
    void preservesCommentsAndRawText()
    {
        String html = "<!-- <div *axIf='x'> --> <style>.x:after { content: '<div *axIf=x>'; }</style>";
        assertEquals(html, TemplateCompiler.normalize(html));
    }
}
