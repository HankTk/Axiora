package example.axiora.app.pages.controls.TextFieldExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxTextField.AxTextField;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-text-field-example",
    templateUrl = "text-field-example.html",
    styleUrl = "text-field-example.css",
    imports =
    {
        Controls.class,
        AxTextField.class
    }
)
public class TextFieldExample
{
    public final Signal<String> draft = signal("");
}
