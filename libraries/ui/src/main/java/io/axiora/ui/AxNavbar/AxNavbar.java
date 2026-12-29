package io.axiora.ui.AxNavbar;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-navbar",
    templateUrl = "ax-navbar.html",
    styleUrl = "ax-navbar.css"
)
public class AxNavbar
{
    @Input
    public final Signal<String> label = signal("Navigation");

    @Input
    public final Signal<String> toggleLabel = signal("Menu");

    @Input
    public final Signal<Boolean> expanded = signal(false);

    public final String menuId = "ax-navbar-" + java.util.UUID.randomUUID();

    @Output
    public final EventEmitter<Boolean> expandedChange = new EventEmitter<>();

    public void toggle()
    {
        expanded.set(!expanded.get());
        expandedChange.emit(expanded.get());
    }
}
