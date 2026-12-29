package io.axiora.ui.AxCloseButton;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-close-button",
    templateUrl = "ax-close-button.html",
    styleUrl = "ax-close-button.css"
)
public class AxCloseButton
{
    @Input
    public final Signal<String> label = signal("Close");

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Output
    public final EventEmitter<Void> action = new EventEmitter<>();

    public void close()
    {
        if (!disabled.get())
        {
            action.emit(null);
        }
    }
}
