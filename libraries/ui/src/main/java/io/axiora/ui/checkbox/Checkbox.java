package io.axiora.ui.checkbox;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.core.EventEmitter;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

/** Checkbox control for Axiora templates. */
@Component(selector = "ax-checkbox", templateUrl = "checkbox.html", styleUrl = "checkbox.css")
public class Checkbox
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<Boolean> checked = signal(false);

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Output
    public final EventEmitter<Boolean> checkedChange = new EventEmitter<>();

    public void publish()
    {
        if (!disabled.get())
        {
            checkedChange.emit(checked.get());
        }
    }
}
