package io.axiora.ui.AxCarousel;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-carousel",
    templateUrl = "ax-carousel.html",
    styleUrl = "ax-carousel.css"
)
public class AxCarousel
{
    @Input
    public final Signal<String> label = signal("Carousel");

    @Input
    public final Signal<String> previousLabel = signal("Previous");

    @Input
    public final Signal<String> nextLabel = signal("Next");

    @Input
    public final Signal<List<Slide>> items = signal(List.of());

    @Input
    public final Signal<Integer> active = signal(0);

    @Input
    public final Signal<Boolean> wrap = signal(true);

    public record Slide(String title, String body) {}

    @Output
    public final EventEmitter<Integer> activeChange = new EventEmitter<>();

    public final Computed<Integer> current = new Computed<>(() ->
            items.get().isEmpty() ? -1 : Math.clamp(active.get(), 0, items.get().size() - 1));

    public final Computed<Integer> last = new Computed<>(() -> items.get().size() - 1);

    public void select(int index)
    {
        if (index >= 0 && index < items.get().size() && index != current.get())
        {
            active.set(index);
            activeChange.emit(index);
        }
    }

    public void previous()
    {
        select(current.get() == 0 && wrap.get() ? items.get().size() - 1 : current.get() - 1);
    }

    public void next()
    {
        int next = current.get() + 1;
        select(next == items.get().size() && wrap.get() ? 0 : next);
    }
}
