package example.axiora.app.pages.controls.DialogExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxDialog.AxDialog;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-dialog-example",
    templateUrl = "dialog-example.html",
    styleUrl = "dialog-example.css",
    imports =
    {
        Controls.class,
        AxDialog.class,
        AxButton.class
    }
)
public class DialogExample
{
    public final Signal<Boolean> open = signal(false);

    public void show()
    {
        open.set(true);
    }

    public final Signal<Boolean> result = signal(null);

    public void record(boolean accepted)
    {
        result.set(accepted);
    }
}
