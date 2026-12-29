package io.axiora.ui.AxPagination;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.List;
import java.util.stream.IntStream;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-pagination",
    templateUrl = "ax-pagination.html",
    styleUrl = "ax-pagination.css"
)
public class AxPagination
{
    @Input
    public final Signal<String> label = signal("Pagination");

    @Input
    public final Signal<String> previousLabel = signal("Previous");

    @Input
    public final Signal<String> nextLabel = signal("Next");

    @Input
    public final Signal<Integer> page = signal(1);

    @Input
    public final Signal<Integer> pageCount = signal(1);

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Output
    public final EventEmitter<Integer> pageChange = new EventEmitter<>();

    public record Page(int number, String current) {}

    public final Computed<Integer> total = new Computed<>(() -> Math.max(0, pageCount.get()));
    public final Computed<Integer> current = new Computed<>(() ->
            total.get() == 0 ? 0 : Math.clamp(page.get(), 1, total.get()));

    // Keep a bounded window even for very large result sets.
    public final Computed<List<Page>> pages = new Computed<>(() ->
    {
        int count = total.get();
        int active = current.get();
        int first = Math.max(1, Math.min(active - 2, count - 4));
        return IntStream.range(0, Math.min(5, count))
                .mapToObj(offset -> new Page(first + offset, first + offset == active ? "page" : null))
                .toList();
    });

    public void previous()
    {
        select(current.get() - 1);
    }

    public void next()
    {
        if (current.get() < total.get())
        {
            select(current.get() + 1);
        }
    }

    public void select(int number)
    {
        if (!disabled.get() && number >= 1 && number <= total.get() && number != current.get())
        {
            page.set(number);
            pageChange.emit(number);
        }
    }
}
