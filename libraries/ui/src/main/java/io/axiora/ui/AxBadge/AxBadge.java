package io.axiora.ui.AxBadge;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-badge",
    templateUrl = "ax-badge.html",
    styleUrl = "ax-badge.css"
)
public class AxBadge
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> variant = signal("secondary");

    @Input
    public final Signal<Boolean> pill = signal(false);
}
