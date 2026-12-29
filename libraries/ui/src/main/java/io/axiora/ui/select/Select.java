package io.axiora.ui.select;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.core.EventEmitter;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

/** Select control for Axiora templates. */
@Component(selector = "ax-select", templateUrl = "select.html", styleUrl = "select.css")
public class Select
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<List<String>> options = signal(List.of());

    @Input
    public final Signal<String> value = signal("");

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
