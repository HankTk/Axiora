package io.axiora.ui.AxOffcanvas;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxCloseButton.AxCloseButton;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-offcanvas",
    templateUrl = "ax-offcanvas.html",
    styleUrl = "ax-offcanvas.css",
    imports = AxCloseButton.class
)
public class AxOffcanvas
{
    @Input
    public final Signal<String> title = signal("");

    @Input
    public final Signal<String> closeLabel = signal("Close");

    @Input
    public final Signal<Boolean> open = signal(false);

    @Input
    public final Signal<String> placement = signal("end");

    @Output
    public final EventEmitter<Boolean> openChange = new EventEmitter<>();

    public final String titleId = "ax-offcanvas-" + UUID.randomUUID();

    public void dismiss()
    {
        if (open.get())
        {
            open.set(false);
            openChange.emit(false);
        }
    }
}
