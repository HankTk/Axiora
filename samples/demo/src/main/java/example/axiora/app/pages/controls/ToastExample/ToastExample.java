package example.axiora.app.pages.controls.ToastExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxToast.AxToast;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-toast-example",
    templateUrl = "toast-example.html",
    styleUrl = "toast-example.css",
    imports =
    {
        Controls.class,
        AxToast.class,
        AxButton.class
    }
)
public class ToastExample
{
    public final Signal<Boolean> open = signal(false);

    public void show()
    {
        open.set(true);
    }
}
