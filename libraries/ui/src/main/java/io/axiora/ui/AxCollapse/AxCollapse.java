package io.axiora.ui.AxCollapse;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-collapse",
    templateUrl = "ax-collapse.html",
    styleUrl = "ax-collapse.css"
)
public class AxCollapse
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<Boolean> expanded = signal(false);

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Output
    public final EventEmitter<Boolean> expandedChange = new EventEmitter<>();

    public final String panelId = "ax-collapse-" + UUID.randomUUID();

    public void toggle()
    {
        if (!disabled.get())
        {
            expanded.set(!expanded.get());
            expandedChange.emit(expanded.get());
        }
    }
}
