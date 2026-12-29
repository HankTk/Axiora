package io.axiora.ui.AxTooltip;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-tooltip",
    templateUrl = "ax-tooltip.html",
    styleUrl = "ax-tooltip.css"
)
public class AxTooltip
{
    @Input
    public final Signal<String> text = signal("");

    public final String tipId = "ax-tooltip-" + UUID.randomUUID();
}
