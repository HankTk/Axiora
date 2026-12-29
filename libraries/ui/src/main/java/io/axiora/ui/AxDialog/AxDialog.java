package io.axiora.ui.AxDialog;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-dialog",
    templateUrl = "ax-dialog.html",
    styleUrl = "ax-dialog.css"
)
public class AxDialog
{
    @Input
    public final Signal<Boolean> open = signal(false);

    @Input
    public final Signal<String> title = signal("");

    @Input
    public final Signal<String> message = signal("");

    @Input
    public final Signal<String> confirmLabel = signal("OK");

    @Input
    public final Signal<String> cancelLabel = signal("Cancel");

    @Output
    public final EventEmitter<Boolean> openChange = new EventEmitter<>();

    @Output
    public final EventEmitter<Boolean> result = new EventEmitter<>();

    public void finish(boolean accepted)
    {
        if (open.get())
        {
            open.set(false);
            openChange.emit(false);
            result.emit(accepted);
        }
    }
}
