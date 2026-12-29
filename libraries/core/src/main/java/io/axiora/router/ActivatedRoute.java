/*
 * Axiora | ActivatedRoute.java
 * Captures the path and decoded parameters for one mounted page.
 */

package io.axiora.router;

import java.util.Map;

public record ActivatedRoute(Route route, String path, Map<String, String> params)
{
    public ActivatedRoute
    {
        params = Map.copyOf(params);
    }

    public String param(String name)
    {
        return params.get(name);
    }
}
