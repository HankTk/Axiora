/*
 * Axiora | TemplateCompiler.java
 * Normalizes template attributes and expands child component markup.
 */

package io.axiora.template;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalizes Angular-style attribute names into valid data-* names before
 * WebKit parses the document. Values and ordinary HTML remain unchanged.
 */
public final class TemplateCompiler
{
    private static final Pattern START_TAG = Pattern.compile(
            "<([A-Za-z][A-Za-z0-9:_-]*)(?:[^<>\"']|\"[^\"]*\"|'[^']*')*>");
    private static final Pattern OPAQUE = Pattern.compile(
            "(?is)<!--.*?-->|<(script|style|textarea|title)(?:\\s[^>]*)?>.*?</\\1\\s*>");
    private static final Pattern ATTR = Pattern.compile(
            "(\\s+)([^\\s=/>]+)(\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+))?");

    private static final Pattern SOURCE_TAG = Pattern.compile(OPAQUE.pattern() + "|" + START_TAG.pattern());

    /** Capture original tag positions before include expansion or component normalization. */
    public static String locate(String source, String resource)
    {
        Matcher tags = SOURCE_TAG.matcher(source);
        StringBuilder output = new StringBuilder();
        String path = resource.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
        int line = 1;
        int start = 0;
        int cursor = 0;
        while (tags.find())
        {
            if (tags.group(1) != null || tags.group().startsWith("<!--"))
            {
                continue;
            }
            while (cursor < tags.start())
            {
                if (source.charAt(cursor++) == '\n')
                {
                    line++;
                    start = cursor;
                }
            }
            String tag = tags.group();
            int end = tag.length() - (tag.endsWith("/>") ? 2 : 1);
            String marker = " data-ax-source=\"" + path + ":" + line + ":" + (tags.start() - start + 1) + "\"";
            tags.appendReplacement(output, Matcher.quoteReplacement(tag.substring(0, end) + marker + tag.substring(end)));
        }
        return tags.appendTail(output).toString();
    }

    private TemplateCompiler()
    {
    }

    public static String normalize(String html)
    {
        return normalize(html, Map.of());
    }

    public static String normalize(String html, Map<String, String> children)
    {
        return normalize(html, children, "", Map.of());
    }

    public static String normalize(String html, Map<String, String> children, String scope,
                                   Map<String, String> hosts)
    {
        StringBuilder output = new StringBuilder();
        Matcher opaque = OPAQUE.matcher(html);
        int start = 0;
        while (opaque.find())
        {
            output.append(normalizeTags(html.substring(start, opaque.start()), children, scope, hosts));
            String block = opaque.group();
            if (!scope.isEmpty() && opaque.group(1) != null)
            {
                int end = START_TAG.matcher(block).results().findFirst().orElseThrow().end();
                output.append(normalizeTags(block.substring(0, end), Map.of(), scope, Map.of()));
                int close = block.lastIndexOf("</");
                String body = block.substring(end, close);
                output.append("style".equalsIgnoreCase(opaque.group(1)) ? CssScope.apply(body, scope) : body);
                output.append(block.substring(close));
            }
            else
            {
                output.append(block);
            }
            start = opaque.end();
        }
        output.append(normalizeTags(html.substring(start), children, scope, hosts));
        return output.toString();
    }

    private static String normalizeTags(String html, Map<String, String> children, String scope,
                                        Map<String, String> hosts)
    {
        Matcher tags = START_TAG.matcher(html);
        StringBuffer output = new StringBuffer();
        while (tags.find())
        {
            String tag = tags.group();
            Matcher attrs = ATTR.matcher(tag);
            StringBuffer normalized = new StringBuffer();
            while (attrs.find())
            {
                String name = rewrite(attrs.group(2));
                String replacement = attrs.group(1) + name + (attrs.group(3) == null ? "" : attrs.group(3));
                attrs.appendReplacement(normalized, Matcher.quoteReplacement(replacement));
            }
            attrs.appendTail(normalized);
            String selector = tags.group(1).toLowerCase(Locale.ROOT);
            String host = hosts.getOrDefault(selector, "");
            int end = normalized.length() - (tag.endsWith("/>") ? 2 : 1);
            if (!scope.isEmpty())
            {
                normalized.insert(end, " data-ax-scope=\"" + scope + "\"");
            }
            if (!host.isEmpty())
            {
                normalized.insert(end, " data-ax-host=\"" + host + "\"");
            }
            String child = children.get(selector);
            if (child != null)
            {
                if (tag.endsWith("/>"))
                {
                    throw new IllegalArgumentException("Use a closing tag for " + tag);
                }
                normalized.append(child);
            }
            tags.appendReplacement(output, Matcher.quoteReplacement(normalized.toString()));
        }
        tags.appendTail(output);
        return output.toString();
    }

    private static String rewrite(String attr)
    {
        String name = attr.toLowerCase(Locale.ROOT);
        if (name.equals("routerlink"))
        {
            return "data-ax-router-link";
        }
        if (name.equals("*axif"))
        {
            return "data-ax-if";
        }
        if (name.equals("*axfor"))
        {
            return "data-ax-for";
        }
        if (name.equals("*axmodel") || name.equals("[(axmodel)]"))
        {
            return "data-ax-model";
        }
        if (name.matches("\\[\\([a-z][a-z0-9-]*\\)\\]"))
        {
            return "data-ax-two-way-" + name.substring(2, name.length() - 2);
        }
        if (name.matches("\\([a-z][a-z0-9-]*\\)"))
        {
            return "data-ax-on-" + name.substring(1, name.length() - 1);
        }
        if (name.matches("\\[[a-z][a-z0-9.:-]*\\]"))
        {
            return "data-ax-prop-" + name.substring(1, name.length() - 1);
        }
        return attr;
    }
}
