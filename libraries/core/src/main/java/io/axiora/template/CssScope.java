/*
 * Axiora | CssScope.java
 * Restricts component selectors to their template while preserving CSS declarations.
 */

package io.axiora.template;

import java.util.Locale;

public final class CssScope
{
    private final String content;
    private final String host;

    private CssScope(String id)
    {
        content = "[data-ax-scope=\"" + id + "\"]";
        host = "[data-ax-host=\"" + id + "\"]";
    }

    public static String apply(String css, String id)
    {
        return id.isEmpty() ? css : new CssScope(id).rules(css);
    }

    private String rules(String css)
    {
        StringBuilder result = new StringBuilder();
        int start = 0;
        while (start < css.length())
        {
            if (css.startsWith("/*", start) || Character.isWhitespace(css.charAt(start)))
            {
                int end = skip(css, start);
                result.append(css, start, end);
                start = end;
                continue;
            }
            int open = find(css, start, "{;");
            if (open == css.length())
            {
                result.append(css.substring(start));
                break;
            }
            String prelude = css.substring(start, open);
            if (css.charAt(open) == ';')
            {
                if (prelude.toLowerCase(Locale.ROOT).startsWith("@import"))
                {
                    throw new IllegalArgumentException("Use globalStyleUrl for CSS imports");
                }
                result.append(prelude).append(';');
                start = open + 1;
                continue;
            }

            int close = find(css, open + 1, "}");
            if (close == css.length())
            {
                throw new IllegalArgumentException("Unclosed CSS rule: " + prelude);
            }
            String body = css.substring(open + 1, close);
            if (prelude.startsWith("@"))
            {
                // Only grouping rules contain selectors. Leave keyframes and font descriptors intact.
                String keyword = prelude.substring(1).split("[^a-zA-Z-]", 2)[0].toLowerCase(Locale.ROOT);
                switch (keyword)
                {
                    case "media", "supports", "layer", "container", "scope", "starting-style" -> body = rules(body);
                }
            }
            else
            {
                prelude = selectors(prelude);
            }
            result.append(prelude).append('{').append(body).append('}');
            start = close + 1;
        }
        return result.toString();
    }

    private String selectors(String text)
    {
        StringBuilder result = new StringBuilder();
        int start = 0;
        while (start < text.length())
        {
            if (text.startsWith("/*", start))
            {
                int next = skip(text, start);
                result.append(text, start, next);
                start = next;
                continue;
            }
            int end = find(text, start, ",>+~ \t\r\n\f");
            if (end > start)
            {
                String part = text.substring(start, end);
                int pseudo = find(part, 0, ":");
                if (part.startsWith(":host(", pseudo))
                {
                    int next = skip(part, pseudo + 5);
                    String condition = part.substring(pseudo + 6, next - 1).trim();
                    if (condition.isEmpty() || find(condition, 0, ",>+~ \t\r\n\f") < condition.length())
                    {
                        throw new IllegalArgumentException(":host() requires a single compound selector");
                    }
                    result.append(part, 0, pseudo).append(host).append(":is(").append(condition)
                            .append(')').append(part.substring(next));
                }
                else if (part.startsWith(":host", pseudo) && (pseudo + 5 == part.length()
                        || ".#[:".indexOf(part.charAt(pseudo + 5)) >= 0))
                {
                    result.append(part, 0, pseudo).append(host).append(part.substring(pseudo + 5));
                }
                else
                {
                    result.append(part, 0, pseudo).append(content).append(part.substring(pseudo));
                }
            }
            if (end < text.length())
            {
                result.append(text.charAt(end));
            }
            start = end + 1;
        }
        return result.toString();
    }

    // Skip quoted strings, comments, attribute selectors, functions, and nested blocks as units.
    private static int find(String text, int start, String delimiters)
    {
        int pos = start;
        while (pos < text.length() && delimiters.indexOf(text.charAt(pos)) < 0)
        {
            pos = skip(text, pos);
        }
        return pos;
    }

    private static int skip(String text, int pos)
    {
        char c = text.charAt(pos);
        if (c == '\\')
        {
            return Math.min(text.length(), pos + 2);
        }
        if (text.startsWith("/*", pos))
        {
            int end = text.indexOf("*/", pos + 2);
            return end < 0 ? text.length() : end + 2;
        }
        if (c == '"' || c == '\'')
        {
            for (int i = pos + 1; i < text.length(); i++)
            {
                if (text.charAt(i) == c)
                {
                    return i + 1;
                }
                if (text.charAt(i) == '\\')
                {
                    i++;
                }
            }
            throw new IllegalArgumentException("Unclosed CSS string");
        }
        String close = switch (c)
        {
            case '(' -> ")";
            case '[' -> "]";
            case '{' -> "}";
            default -> null;
        };
        if (close == null)
        {
            return pos + 1;
        }
        int end = find(text, pos + 1, close);
        if (end == text.length())
        {
            throw new IllegalArgumentException("Missing CSS delimiter: " + close);
        }
        return end + 1;
    }
}
