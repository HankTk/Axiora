package io.axiora.ui.textfield;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.core.EventEmitter;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

/** TextField control for Axiora templates. */
@Component(selector = "ax-text-field", templateUrl = "text-field.html", styleUrl = "text-field.css")
public class TextField
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> value = signal("");

    @Input
    public final Signal<String> placeholder = signal("");

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Output
    public final EventEmitter<String> valueChange = new EventEmitter<>();

    public void publish()
    {
        if (!disabled.get())
        {
            valueChange.emit(value.get());
        }
    }
}
