package example.axiora.app.pages.controls.ModalExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxModal.AxModal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-modal-example",
    templateUrl = "modal-example.html",
    styleUrl = "modal-example.css",
    imports =
    {
        Controls.class,
        AxModal.class,
        AxButton.class
    }
)
public class ModalExample
{
    public final Signal<Boolean> open = signal(false);

    public void show()
    {
        open.set(true);
    }
}
