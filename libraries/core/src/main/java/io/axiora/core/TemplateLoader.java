/*
 * Axiora | TemplateLoader.java
 * Expands nested HTML fragments and loads their associated stylesheets.
 */

package io.axiora.core;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TemplateLoader
{
    private static final Pattern INCLUDE = Pattern.compile(
            "(?m)^(\\h*)<!--\\h*ax-include\\h+([\\w./-]+\\.html)\\h*-->\\h*$");

    record Template(String html, String css)
    {
    }

    static Template load(String name, String style, Function<String, String> resource)
    {
        Set<String> styles = new LinkedHashSet<>();
        if (!style.isBlank())
        {
            styles.add(style);
        }
        String html = expand(name, resource, new LinkedHashSet<>(), styles);
        StringBuilder css = new StringBuilder();
        for (String path : styles)
        {
            String content = resource.apply(path);
            if (content != null)
            {
                css.append(content).append('\n');
            }
            else if (path.equals(style))
            {
                throw missing(path);
            }
        }
        return new Template(html, css.toString());
    }

    private static IllegalArgumentException missing(String path)
    {
        return new IllegalArgumentException("Component resource not found: " + path);
    }

    private static String expand(String name, Function<String, String> resource,
                                 Set<String> active, Set<String> styles)
    {
        if (!active.add(name))
        {
            throw new IllegalArgumentException("Circular ax-include: " + String.join(" -> ", active) + " -> " + name);
        }
        String directory = name.substring(0, name.lastIndexOf('/') + 1);
        String source = resource.apply(name);
        if (source == null)
        {
            throw missing(name);
        }
        String html = INCLUDE.matcher(source).replaceAll(match ->
        {
            String path = match.group(2);
            int offset = match.start() + match.group(1).length();
            String location = name + ":" + (source.substring(0, offset).chars().filter(c -> c == '\n').count() + 1)
                    + ":" + (match.group(1).length() + 1);
            for (String part : path.split("/"))
            {
                if (part.isEmpty() || part.equals(".") || part.equals(".."))
                {
                    throw new IllegalArgumentException(location + ": Invalid ax-include path: " + path);
                }
            }
            String child = directory + path;
            styles.add(child.substring(0, child.length() - ".html".length()) + ".css");
            String fragment;
            try
            {
                fragment = expand(child, resource, active, styles);
            }
            catch (IllegalArgumentException failure)
            {
                throw new IllegalArgumentException(location + ": " + failure.getMessage(), failure);
            }
            String indent = match.group(1);
            return Matcher.quoteReplacement(fragment.lines()
                    .map(line -> line.isEmpty() ? "" : indent + line)
                    .collect(java.util.stream.Collectors.joining("\n")));
        });
        active.remove(name);
        return html;
    }
}
