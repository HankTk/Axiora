package example.axiora.app.pages.controls.OffcanvasExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxOffcanvas.AxOffcanvas;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-offcanvas-example",
    templateUrl = "offcanvas-example.html",
    styleUrl = "offcanvas-example.css",
    imports =
    {
        Controls.class,
        AxOffcanvas.class,
        AxButton.class
    }
)
public class OffcanvasExample
{
    public final Signal<Boolean> open = signal(false);

    public void show()
    {
        open.set(true);
    }
}
