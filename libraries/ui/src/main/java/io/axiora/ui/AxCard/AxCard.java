package io.axiora.ui.AxCard;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-card",
    templateUrl = "ax-card.html",
    styleUrl = "ax-card.css"
)
public class AxCard
{
    @Input
    public final Signal<String> title = signal("");

    @Input
    public final Signal<String> cardClass = signal("");
}
