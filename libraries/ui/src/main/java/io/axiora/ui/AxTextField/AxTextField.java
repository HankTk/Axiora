package io.axiora.ui.AxTextField;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.core.EventEmitter;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

/** TextField control for Axiora templates. */
@Component(
    selector = "ax-text-field",
    templateUrl = "ax-text-field.html",
    styleUrl = "ax-text-field.css"
)
public class AxTextField
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> value = signal("");

    @Input
    public final Signal<String> placeholder = signal("");

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Input
    public final Signal<String> autocomplete = signal(null);

    @Input
    public final Signal<String> inputId = signal(null);

    @Input
    public final Signal<String> describedBy = signal(null);

    @Input
    public final Signal<Boolean> required = signal(false);

    @Input
    public final Signal<Boolean> invalid = signal(false);

    @Output
    public final EventEmitter<String> valueChange = new EventEmitter<>();

    @Output
    public final EventEmitter<Void> blurred = new EventEmitter<>();

    public void onBlur()
    {
        blurred.emit(null);
    }

    public void publish()
    {
        if (!disabled.get())
        {
            valueChange.emit(value.get());
        }
    }
}
