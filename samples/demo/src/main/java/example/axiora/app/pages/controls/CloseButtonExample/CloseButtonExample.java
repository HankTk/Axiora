package example.axiora.app.pages.controls.CloseButtonExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxCloseButton.AxCloseButton;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-close-button-example",
    templateUrl = "close-button-example.html",
    styleUrl = "close-button-example.css",
    imports =
    {
        Controls.class,
        AxCloseButton.class,
        AxButton.class
    }
)
public class CloseButtonExample
{
    public final Signal<Boolean> visible = signal(true);

    public void toggle()
    {
        visible.update(value -> !value);
    }
}
