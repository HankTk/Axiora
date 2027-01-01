package example.axiora.app.pages.controls;

import example.axiora.app.AppRoutes;
import io.axiora.core.Component;
import io.axiora.router.ActivatedRoute;
import io.axiora.router.Route;
import io.axiora.router.Routes;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Component(
    selector = "app-controls",
    templateUrl = "controls.html",
    styleUrl = "controls.css"
)
public class Controls
{
    public record Item(String value, String label) {}

    private static final List<Item> COMPONENTS = Arrays.stream(AppRoutes.class.getAnnotation(Routes.class).value())
            .filter(route -> route.path().startsWith("/ui/") && !route.path().equals("/ui/examples"))
            .map(route -> new Item(route.path(), name(route)))
            .sorted(Comparator.comparing(Item::label))
            .toList();

    private static String name(Route route)
    {
        return "Ax" + route.component().getSimpleName().replaceFirst("Example$", "");
    }

    public final List<Item> components;
    public final String current;
    public final boolean combined;

    public Controls(ActivatedRoute route)
    {
        combined = route.path().equals("/ui/examples");
        current = name(route.route());
        components = route.path().equals("/ui")
                ? COMPONENTS.stream().map(item -> item.value().equals("/ui/button")
                        ? new Item("/ui", item.label()) : item).toList()
                : COMPONENTS;
    }
}
