package io.axiora.ui.AxScrollspy;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.List;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-scrollspy",
    templateUrl = "ax-scrollspy.html",
    styleUrl = "ax-scrollspy.css"
)
public class AxScrollspy
{
    @Input
    public final Signal<String> label = signal("Contents");

    @Input
    public final Signal<List<Section>> items = signal(List.of());

    @Input
    public final Signal<Integer> active = signal(0);

    public record Section(String title, String body) {}

    public final String prefix = "ax-scrollspy-" + UUID.randomUUID();

    @Output
    public final EventEmitter<Integer> activeChange = new EventEmitter<>();

    public final Computed<Integer> current = new Computed<>(() ->
            items.get().isEmpty() ? -1 : Math.clamp(active.get(), 0, items.get().size() - 1));

    public void select(int index)
    {
        if (index >= 0 && index < items.get().size() && index != current.get())
        {
            active.set(index);
            activeChange.emit(index);
        }
    }
}
