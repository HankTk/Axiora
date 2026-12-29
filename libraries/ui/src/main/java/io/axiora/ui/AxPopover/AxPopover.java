package io.axiora.ui.AxPopover;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-popover",
    templateUrl = "ax-popover.html",
    styleUrl = "ax-popover.css"
)
public class AxPopover
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> heading = signal("");

    @Input
    public final Signal<String> message = signal("");

    @Input
    public final Signal<Boolean> open = signal(false);

    public final String panelId = "ax-popover-" + UUID.randomUUID();

    public final Computed<String> description = new Computed<>(() -> open.get() ? panelId : null);

    @Output
    public final EventEmitter<Boolean> openChange = new EventEmitter<>();

    public void toggle()
    {
        open.set(!open.get());
        openChange.emit(open.get());
    }
}
