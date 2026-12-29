package io.axiora.ui.AxBreadcrumb;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-breadcrumb",
    templateUrl = "ax-breadcrumb.html",
    styleUrl = "ax-breadcrumb.css"
)
public class AxBreadcrumb
{
    @Input
    public final Signal<String> label = signal("Breadcrumb");

    @Input
    public final Signal<List<Item>> parents = signal(List.of());

    @Input
    public final Signal<String> current = signal("");

    /** An ancestor in the current route, ordered from root to immediate parent. */
    public record Item(String label, String path) {}
}
