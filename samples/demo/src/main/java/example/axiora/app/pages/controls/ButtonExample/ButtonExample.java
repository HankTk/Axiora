package example.axiora.app.pages.controls.ButtonExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-button-example",
    templateUrl = "button-example.html",
    styleUrl = "button-example.css",
    imports =
    {
        Controls.class,
        AxButton.class
    }
)
public class ButtonExample
{
    public final List<String> colors = List.of("primary", "secondary", "success", "danger", "warning", "info", "light", "dark");
    public final Signal<Boolean> pressed = signal(true);
}
