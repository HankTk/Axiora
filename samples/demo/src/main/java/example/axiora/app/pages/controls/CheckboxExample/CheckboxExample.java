package example.axiora.app.pages.controls.CheckboxExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxCheckbox.AxCheckbox;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-checkbox-example",
    templateUrl = "checkbox-example.html",
    styleUrl = "checkbox-example.css",
    imports =
    {
        Controls.class,
        AxCheckbox.class
    }
)
public class CheckboxExample
{
    public final Signal<Boolean> checked = signal(false);
}
