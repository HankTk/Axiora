package io.axiora.ui.AxPlaceholder;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-placeholder",
    templateUrl = "ax-placeholder.html",
    styleUrl = "ax-placeholder.css"
)
public class AxPlaceholder
{
    @Input
    public final Signal<Integer> width = signal(100);

    @Input
    public final Signal<Boolean> animated = signal(true);

    public final Computed<String> widthStyle = new Computed<>(() ->
            "width: " + Math.clamp(width.get(), 0, 100) + "%");
}
