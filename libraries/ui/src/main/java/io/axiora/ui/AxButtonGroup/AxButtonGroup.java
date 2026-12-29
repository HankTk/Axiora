package io.axiora.ui.AxButtonGroup;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-button-group",
    templateUrl = "ax-button-group.html",
    styleUrl = "ax-button-group.css"
)
public class AxButtonGroup
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<Boolean> vertical = signal(false);

    @Input
    public final Signal<Boolean> disabled = signal(false);
}
