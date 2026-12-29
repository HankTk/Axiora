/*
 * Axiora | Counter.java
 * Provides a small reactive component for the standalone counter sample.
 */

package sample.counter;

import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;

@Component(
    imports = AxButton.class,
    selector = "sample-counter",
    templateUrl = "counter.html",
    styleUrl = "counter.css"
)
public class Counter
{
    public final Signal<Integer> count = new Signal<>(0);

    public void increment()
    {
        count.update(value -> value + 1);
    }
}
