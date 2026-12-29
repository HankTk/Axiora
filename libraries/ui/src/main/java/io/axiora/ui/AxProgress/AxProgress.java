package io.axiora.ui.AxProgress;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-progress",
    templateUrl = "ax-progress.html",
    styleUrl = "ax-progress.css"
)
public class AxProgress
{
    @Input
    public final Signal<String> label = signal("Progress");

    @Input
    public final Signal<Integer> value = signal(0);

    @Input
    public final Signal<Integer> max = signal(100);

    public final Computed<Integer> limit = new Computed<>(() -> Math.max(1, max.get()));
    public final Computed<Integer> current = new Computed<>(() -> Math.clamp(value.get(), 0, limit.get()));
    public final Computed<String> width = new Computed<>(() -> "width: " + (100.0 * current.get() / limit.get()) + "%");
}
