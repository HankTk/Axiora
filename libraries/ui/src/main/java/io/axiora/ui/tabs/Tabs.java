package io.axiora.ui.tabs;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(selector = "ax-tabs", templateUrl = "tabs.html", styleUrl = "tabs.css")
public class Tabs
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<List<String>> items = signal(List.of());

    @Input
    public final Signal<Integer> selected = signal(0);

    @Output
    public final EventEmitter<Integer> selectedChange = new EventEmitter<>();

    public void select(int index)
    {
        if (index != selected.get())
        {
            selected.set(index);
            selectedChange.emit(index);
        }
    }
}
