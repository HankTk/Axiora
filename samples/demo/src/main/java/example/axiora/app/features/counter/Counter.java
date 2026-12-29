/*
 * Axiora | Counter.java
 * Displays the parent count and emits changes requested by the user.
 */

package example.axiora.app.features.counter;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.button.Button;
import static io.axiora.reactive.Signals.*;

@Component(
    imports = Button.class,
    selector = "app-counter",
    templateUrl = "counter.html",
    styleUrl = "counter.css"
)
public class Counter
{
    @Input
    public final Signal<Integer> count = signal(0);

    @Output
    public final EventEmitter<Integer> countChange = new EventEmitter<>();

    public final Computed<Integer> doubleCount = computed(() -> count.get() * 2);

    public void increment()
    {
        countChange.emit(count.get() + 1);
    }

    public void decrement()
    {
        countChange.emit(count.get() - 1);
    }

    public void reset()
    {
        countChange.emit(0);
    }
}
