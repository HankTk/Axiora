/*
 * Axiora | Router.java
 * Matches local paths and commits history only after a successful page transition.
 */

package io.axiora.router;

import io.axiora.core.Component;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

import static io.axiora.reactive.Signals.*;

public final class Router
{
    private record State(ActivatedRoute route, int index, int size)
    {
    }

    private final List<ActivatedRoute> history = new ArrayList<>();
    private final Signal<State> state = signal(new State(null, -1, 0));
    private final List<Route> routes;
    private final String initial;
    private Predicate<ActivatedRoute> outlet;
    private int index = -1;
    private boolean navigating;

    public final Computed<ActivatedRoute> current = computed(() -> state.get().route());
    public final Computed<String> path = computed(() -> current.get() == null ? "" : current.get().path());
    public final Computed<Boolean> canGoBack = computed(() -> state.get().index() > 0);
    public final Computed<Boolean> canGoForward = computed(() -> state.get().index() + 1 < state.get().size());

    public Router(Class<?> table)
    {
        Routes definition = table.getAnnotation(Routes.class);
        if (definition == null)
        {
            throw new IllegalArgumentException("Missing @Routes on " + table.getName());
        }
        routes = List.of(definition.value());
        initial = normalize(definition.initial());
        var patterns = new HashSet<String>();
        for (Route route : routes)
        {
            if (!route.component().isAnnotationPresent(Component.class))
            {
                throw new IllegalArgumentException("Missing @Component on " + route.component().getName());
            }
            String pattern = route.path();
            if (!pattern.equals("**"))
            {
                pattern = normalize(pattern);
                var parameters = new HashSet<String>();
                for (String part : pattern.split("/"))
                {
                    if (part.startsWith(":") && (!part.matches(":[A-Za-z_][A-Za-z0-9_]*") || !parameters.add(part)))
                    {
                        throw new IllegalArgumentException("Invalid route parameter in " + pattern);
                    }
                }
                pattern = pattern.replaceAll("/:[^/]+", "/:");
            }
            if (!patterns.add(pattern))
            {
                throw new IllegalArgumentException("Duplicate route pattern " + pattern);
            }
        }
        if (match(initial) == null)
        {
            throw new IllegalArgumentException("No route for initial path " + initial);
        }
    }

    private static String normalize(String path)
    {
        if (!path.startsWith("/") || path.contains("//") || path.contains("?") || path.contains("#"))
        {
            throw new IllegalArgumentException("Expected an absolute application path: " + path);
        }
        return path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
    }

    private ActivatedRoute match(String path)
    {
        String[] parts = path.split("/");
        Route fallback = null;
        for (Route route : routes)
        {
            if (route.path().equals("**"))
            {
                fallback = route;
                continue;
            }
            String[] pattern = route.path().split("/");
            if (parts.length != pattern.length)
            {
                continue;
            }
            var params = new HashMap<String, String>();
            boolean matches = true;
            for (int i = 1; i < parts.length; i++)
            {
                if (pattern[i].startsWith(":"))
                {
                    String decoded = URLDecoder.decode(parts[i].replace("+", "%2B"), StandardCharsets.UTF_8);
                    params.put(pattern[i].substring(1), decoded);
                }
                else if (!pattern[i].equals(parts[i]))
                {
                    matches = false;
                    break;
                }
            }
            if (matches)
            {
                return new ActivatedRoute(route, path, params);
            }
        }
        return fallback == null ? null : new ActivatedRoute(fallback, path, Map.of());
    }

    public boolean navigate(String path)
    {
        String target = normalize(path);
        if (outlet == null || navigating)
        {
            return false;
        }
        if (index >= 0 && history.get(index).path().equals(target))
        {
            return true;
        }
        ActivatedRoute destination = match(target);
        return destination != null && transition(destination, -1);
    }

    public boolean back()
    {
        return index > 0 && transition(history.get(index - 1), index - 1);
    }

    public boolean forward()
    {
        return index + 1 < history.size() && transition(history.get(index + 1), index + 1);
    }

    private boolean transition(ActivatedRoute destination, int target)
    {
        if (outlet == null || navigating)
        {
            return false;
        }
        navigating = true;
        try
        {
            if (!outlet.test(destination))
            {
                return false;
            }
            if (target < 0)
            {
                history.subList(index + 1, history.size()).clear();
                history.add(destination);
                target = history.size() - 1;
            }
            index = target;
            state.set(new State(destination, index, history.size()));
            return true;
        }
        finally
        {
            navigating = false;
        }
    }

    /** Attach one live outlet and return its teardown callback. */
    public Runnable attach(Predicate<ActivatedRoute> activate)
    {
        if (outlet != null)
        {
            throw new IllegalStateException("Only one router-outlet can be active");
        }
        outlet = Objects.requireNonNull(activate);
        try
        {
            if (index < 0)
            {
                navigate(initial);
            }
            else
            {
                transition(history.get(index), index);
            }
        }
        catch (RuntimeException | Error failure)
        {
            outlet = null;
            throw failure;
        }
        return () ->
        {
            if (outlet == activate)
            {
                outlet = null;
            }
        };
    }
}
