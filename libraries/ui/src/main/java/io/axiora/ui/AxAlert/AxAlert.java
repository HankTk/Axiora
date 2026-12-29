package io.axiora.ui.AxAlert;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxCloseButton.AxCloseButton;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-alert",
    templateUrl = "ax-alert.html",
    styleUrl = "ax-alert.css",
    imports = AxCloseButton.class
)
public class AxAlert
{
    @Input
    public final Signal<String> message = signal("");

    @Input
    public final Signal<String> variant = signal("info");

    @Input
    public final Signal<Boolean> open = signal(true);

    @Input
    public final Signal<Boolean> dismissible = signal(false);

    @Input
    public final Signal<String> closeLabel = signal("Close");

    @Output
    public final EventEmitter<Boolean> openChange = new EventEmitter<>();

    public void dismiss()
    {
        if (dismissible.get() && open.get())
        {
            open.set(false);
            openChange.emit(false);
        }
    }
}
