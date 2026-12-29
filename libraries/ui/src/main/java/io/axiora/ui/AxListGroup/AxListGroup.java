package io.axiora.ui.AxListGroup;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-list-group",
    templateUrl = "ax-list-group.html",
    styleUrl = "ax-list-group.css"
)
public class AxListGroup
{
    @Input
    public final Signal<String> label = signal(null);

    @Input
    public final Signal<Boolean> flush = signal(false);

    @Input
    public final Signal<Boolean> numbered = signal(false);
}
