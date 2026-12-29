package io.axiora.ui.AxSpinner;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-spinner",
    templateUrl = "ax-spinner.html",
    styleUrl = "ax-spinner.css"
)
public class AxSpinner
{
    @Input
    public final Signal<String> label = signal("Loading");

    @Input
    public final Signal<Boolean> small = signal(false);
}
