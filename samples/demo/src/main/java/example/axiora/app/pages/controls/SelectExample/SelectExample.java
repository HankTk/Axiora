package example.axiora.app.pages.controls.SelectExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxSelect.AxSelect;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-select-example",
    templateUrl = "select-example.html",
    styleUrl = "select-example.css",
    imports =
    {
        Controls.class,
        AxSelect.class
    }
)
public class SelectExample
{
    public final List<String> options = List.of("P1", "P2", "P3");
    public final Signal<String> priority = signal("P2");
}
