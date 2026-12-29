package io.axiora.ui.AxRadioButton;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-radio-button",
    templateUrl = "ax-radio-button.html",
    styleUrl = "ax-radio-button.css"
)
public class AxRadioButton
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

    public final String group = "ax-radio-" + java.util.UUID.randomUUID();

    public void choose(String option)
    {
        if (!disabled.get())
        {
            value.set(option);
            valueChange.emit(option);
        }
    }
}
