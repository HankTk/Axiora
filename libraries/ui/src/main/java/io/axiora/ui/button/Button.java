package io.axiora.ui.button;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.core.EventEmitter;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

/** Button control for Axiora templates. */
@Component(selector = "ax-button", templateUrl = "button.html", styleUrl = "button.css")
public class Button
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Input
    public final Signal<String> type = signal("button");

    @Input
    public final Signal<String> buttonClass = signal("ax-default");

    @Input
    public final Signal<String> iconClass = signal("");

    @Input
    public final Signal<String> ariaLabel = signal(null);

    @Input
    public final Signal<Boolean> pressed = signal(null);

    @Output
    public final EventEmitter<Void> action = new EventEmitter<>();

    public void activate()
    {
        if (!disabled.get())
        {
            action.emit(null);
        }
    }
}
