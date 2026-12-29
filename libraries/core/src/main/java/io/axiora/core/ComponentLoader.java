/*
 * Axiora | ComponentLoader.java
 * Validates component dependencies and assembles templates, stylesheets, and scripts.
 */

package io.axiora.core;

import io.axiora.router.Routes;
import io.axiora.template.TemplateCompiler;
import io.axiora.template.CssScope;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ComponentLoader
{
    private static final Pattern FONT_URL = Pattern.compile(
            "(?i)url\\(\\s*(['\"]?)([\\w./-]+\\.woff2?)\\1\\s*\\)");

    private final Map<Class<?>, String> compiled = new HashMap<>();
    private final Map<Class<?>, String> scopes = new HashMap<>();
    private final LinkedHashSet<Class<?>> active = new LinkedHashSet<>();
    private final StringBuilder css = new StringBuilder();

    record Page(String html, String css, String scripts)
    {
    }

    static Page load(Class<?> root)
    {
        return load(root, null);
    }

    static Page load(Class<?> root, Injector injector)
    {
        ComponentLoader loader = new ComponentLoader();
        try
        {
            return loader.page(root);
        }
        catch (RuntimeException | Error failure)
        {
            if (injector != null)
            {
                Class<?> source = loader.active.isEmpty() ? root : loader.active.getLast();
                injector.report(source, "template", failure);
            }
            throw failure;
        }
    }

    private Page page(Class<?> root)
    {
        String html = compile(root);
        StringBuilder scripts = new StringBuilder();
        for (String path : new LinkedHashSet<>(List.of(annotation(root).globalScriptUrls())))
        {
            String source = resource(root, path);
            if (source == null)
            {
                throw new IllegalArgumentException("Missing global script: " + path);
            }
            // Keep classic scripts separate and prevent raw text from closing the script element.
            if (source.toLowerCase(Locale.ROOT).contains("</script"))
            {
                throw new IllegalArgumentException("Unexpected closing script tag in " + path);
            }
            scripts.append("<script>\n").append(source).append("\n</script>\n");
        }
        return new Page(html, css.toString(), scripts.toString());
    }

    private String compile(Class<?> type)
    {
        if (compiled.containsKey(type))
        {
            return compiled.get(type);
        }
        if (!active.add(type))
        {
            throw new IllegalArgumentException("Circular component import: " + type.getName());
        }
        Component component = annotation(type);
        if (active.size() != 1 && component.globalScriptUrls().length != 0)
        {
            throw new IllegalArgumentException("Only the root component can declare global scripts");
        }
        Set<String> styles = new LinkedHashSet<>(List.of(component.globalStyleUrls()));
        if (!component.globalStyleUrl().isBlank())
        {
            styles.add(component.globalStyleUrl());
        }
        for (String path : styles)
        {
            if (active.size() != 1)
            {
                throw new IllegalArgumentException("Only the root component can declare global stylesheets");
            }
            String global = resource(type, path);
            if (global == null)
            {
                throw new IllegalArgumentException("Missing global stylesheet: " + path);
            }
            css.append(resolveFonts(type, path, global)).append('\n');
        }
        String scope = component.encapsulation() == ViewEncapsulation.EMULATED ? "c" + scopes.size() : "";
        scopes.put(type, scope);
        String templatePath = component.templateUrl();
        if (!templatePath.startsWith("/"))
        {
            templatePath = "/" + type.getPackageName().replace('.', '/') + "/" + templatePath;
        }
        var template = TemplateLoader.load(templatePath, component.styleUrl(),
                name ->
                {
                    String source = resource(type, name);
                    if (source == null || !name.endsWith(".html"))
                    {
                        return source;
                    }
                    return TemplateCompiler.locate(source, name);
                });
        css.append(CssScope.apply(template.css(), scope));
        Map<String, String> hosts = new HashMap<>();
        Map<String, String> children = new HashMap<>();
        for (Class<?> child : component.imports())
        {
            String selector = annotation(child).selector();
            if (!selector.matches("[a-z][a-z0-9]*-[a-z0-9-]+") || children.containsKey(selector))
            {
                throw new IllegalArgumentException("Invalid or duplicate component selector: " + selector);
            }
            children.put(selector, compile(child));
            hosts.put(selector, scopes.get(child));
        }
        if (component.routes() != void.class)
        {
            if (active.size() != 1 || children.containsKey("router-outlet"))
            {
                throw new IllegalArgumentException("Routing requires a root component with a reserved router-outlet");
            }
            children.put("router-outlet", routeTemplates(component.routes()));
        }
        String html = TemplateCompiler.normalize(template.html(), children, scope, hosts);
        active.remove(type);
        compiled.put(type, html);
        return html;
    }

    // WebKit parses each prototype once. The outlet detaches them before binding any page.
    private String routeTemplates(Class<?> table)
    {
        Routes routes = table.getAnnotation(Routes.class);
        if (routes == null)
        {
            throw new IllegalArgumentException("Missing @Routes on " + table.getName());
        }
        var templates = new StringBuilder();
        var selectors = new HashMap<String, Class<?>>();
        for (var route : routes.value())
        {
            Class<?> type = route.component();
            String selector = annotation(type).selector();
            Class<?> previous = selectors.putIfAbsent(selector, type);
            if (previous == type)
            {
                continue;
            }
            if (previous != null || !selector.matches("[a-z][a-z0-9]*-[a-z0-9-]+"))
            {
                throw new IllegalArgumentException("Invalid or duplicate route selector: " + selector);
            }
            String html = compile(type);
            templates.append("<").append(selector).append(" data-ax-host=\"")
                    .append(scopes.get(type)).append("\">").append(html)
                    .append("</").append(selector).append(">");
        }
        return templates.toString();
    }

    // Inline styles lose the base URL of the original stylesheet in WebView.
    private static String resolveFonts(Class<?> type, String stylesheet, String source)
    {
        String directory = stylesheet.substring(0, stylesheet.lastIndexOf('/') + 1);
        return FONT_URL.matcher(source).replaceAll(match ->
        {
            String name = match.group(2);
            var font = type.getResource(name.startsWith("/") ? name : directory + name);
            if (font == null)
            {
                return Matcher.quoteReplacement(match.group());
            }
            return Matcher.quoteReplacement("url(\"" + font.toExternalForm() + "\")");
        });
    }

    private static Component annotation(Class<?> type)
    {
        Component component = type.getAnnotation(Component.class);
        if (component == null)
        {
            throw new IllegalArgumentException("Missing @Component: " + type.getName());
        }
        return component;
    }

    private static String resource(Class<?> type, String name)
    {
        try (InputStream stream = type.getResourceAsStream(name))
        {
            if (stream == null)
            {
                return null;
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException error)
        {
            throw new IllegalStateException("Cannot read resource " + name, error);
        }
    }
}
