package io.axiora.ui.AxTabs;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxNav.AxNav;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-tabs",
    templateUrl = "ax-tabs.html",
    styleUrl = "ax-tabs.css"
)
public class AxTabs
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> variant = signal("tabs");

    @Input
    public final Signal<String> alignment = signal("start");

    @Input
    public final Signal<Boolean> fill = signal(false);

    @Input
    public final Signal<Boolean> justified = signal(false);

    @Input
    public final Signal<Boolean> vertical = signal(false);

    @Input
    public final Signal<Boolean> fade = signal(false);

    @Input
    public final Signal<Boolean> linked = signal(false);

    @Input
    public final Signal<List<String>> items = signal(List.of());

    @Input
    public final Signal<Integer> selected = signal(0);

    @Input
    public final Signal<List<Integer>> disabled = signal(List.of());

    @Output
    public final EventEmitter<Integer> selectedChange = new EventEmitter<>();

    public final String prefix = "ax-tabs-" + UUID.randomUUID();
    public final Computed<String> classes = new Computed<>(() ->
            AxNav.styles(variant.get(), alignment.get(), fill.get(), justified.get(), vertical.get()));
    public final Computed<String> orientation = new Computed<>(() -> vertical.get() ? "vertical" : "horizontal");

    public record Tab(String label, boolean disabled, String id, String panel) {}

    public final Computed<List<Tab>> tabs = new Computed<>(() ->
    {
        var labels = items.get();
        var skipped = disabled.get();
        return IntStream.range(0, labels.size()).mapToObj(i -> new Tab(labels.get(i), skipped.contains(i),
                prefix + "-tab-" + i, linked.get() ? prefix + "-panel-" + i : null)).toList();
    });

    public final Computed<Integer> current = new Computed<>(() ->
    {
        int index = selected.get();
        var entries = tabs.get();
        if (index >= 0 && index < entries.size() && !entries.get(index).disabled()) return index;
        return IntStream.range(0, entries.size()).filter(i -> !entries.get(i).disabled()).findFirst().orElse(-1);
    });

    private boolean managed;

    public void connected()
    {
        managed = true;
    }

    public void activate(int index)
    {
        if (!managed) select(index);
    }

    public void select(int index)
    {
        if (index >= 0 && index < tabs.get().size() && !tabs.get().get(index).disabled() && index != selected.get())
        {
            selected.set(index);
            selectedChange.emit(index);
        }
    }
}
