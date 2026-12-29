package io.axiora.ui.AxAccordion;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-accordion",
    templateUrl = "ax-accordion.html",
    styleUrl = "ax-accordion.css"
)
public class AxAccordion
{
    @Input
    public final Signal<List<Item>> items = signal(List.of());

    @Input
    public final Signal<Integer> active = signal(-1);

    @Output
    public final EventEmitter<Integer> activeChange = new EventEmitter<>();

    public record Item(String title, String body, boolean disabled)
    {
        public Item(String title, String body)
        {
            this(title, body, false);
        }
    }

    public record Panel(Item item, String headerId, String panelId) {}

    private final String prefix = "ax-accordion-" + UUID.randomUUID();
    public final Computed<List<Panel>> panels = new Computed<>(() ->
    {
        var sections = items.get();
        return IntStream.range(0, sections.size()).mapToObj(i ->
                new Panel(sections.get(i), prefix + "-header-" + i, prefix + "-panel-" + i)).toList();
    });

    public void toggle(int index)
    {
        if (index < 0 || index >= items.get().size() || items.get().get(index).disabled())
        {
            return;
        }
        active.set(active.get() == index ? -1 : index);
        activeChange.emit(active.get());
    }
}
