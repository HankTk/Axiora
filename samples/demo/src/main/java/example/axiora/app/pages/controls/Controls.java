package example.axiora.app.pages.controls;

import example.axiora.app.AppRoutes;
import io.axiora.core.Component;
import io.axiora.router.ActivatedRoute;
import io.axiora.router.Route;
import io.axiora.router.Router;
import io.axiora.router.Routes;
import io.axiora.ui.AxSelect.AxSelect;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component(
    selector = "app-controls",
    templateUrl = "controls.html",
    styleUrl = "controls.css",
    imports = AxSelect.class
)
public class Controls
{
    private static final Map<String, String> PATHS = Arrays.stream(AppRoutes.class.getAnnotation(Routes.class).value())
            .filter(route -> route.path().startsWith("/ui/") && !route.path().equals("/ui/examples"))
            .collect(Collectors.toUnmodifiableMap(Controls::name, Route::path));

    private static String name(Route route)
    {
        return "Ax" + route.component().getSimpleName().replaceFirst("Example$", "");
    }

    public final List<String> components = PATHS.keySet().stream().sorted().toList();
    public final String current;
    public final boolean combined;
    private final Router router;

    public Controls(ActivatedRoute route, Router router)
    {
        this.router = router;
        combined = route.path().equals("/ui/examples");
        current = name(route.route());
    }

    public void navigate(String component)
    {
        router.navigate(PATHS.get(component));
    }
}
