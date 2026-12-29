package io.axiora.ui.AxTable;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

/** Table control for Axiora templates. */
@Component(
    selector = "ax-table",
    templateUrl = "ax-table.html",
    styleUrl = "ax-table.css"
)
public class AxTable
{
    @Input
    public final Signal<String> caption = signal("");

    @Input
    public final Signal<List<String>> columns = signal(List.of());

    @Input
    public final Signal<List<List<String>>> rows = signal(List.of());

    @Input
    public final Signal<String> emptyText = signal("");
}
