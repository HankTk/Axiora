package example.axiora.app.pages.controls.RadioButtonExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxRadioButton.AxRadioButton;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-radio-button-example",
    templateUrl = "radio-button-example.html",
    styleUrl = "radio-button-example.css",
    imports =
    {
        Controls.class,
        AxRadioButton.class
    }
)
public class RadioButtonExample
{
    public final List<String> options = List.of("P1", "P2", "P3");
    public final Signal<String> priority = signal("P2");
}
