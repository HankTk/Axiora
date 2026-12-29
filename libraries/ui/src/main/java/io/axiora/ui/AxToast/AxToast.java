package io.axiora.ui.AxToast;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxCloseButton.AxCloseButton;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-toast",
    templateUrl = "ax-toast.html",
    styleUrl = "ax-toast.css",
    imports = AxCloseButton.class
)
public class AxToast
{
    @Input
    public final Signal<String> message = signal("");

    @Input
    public final Signal<String> closeLabel = signal("Close");

    @Input
    public final Signal<Boolean> open = signal(false);

    @Input
    public final Signal<Integer> delay = signal(5000);

    @Input
    public final Signal<Integer> revision = signal(0);

    @Output
    public final EventEmitter<Boolean> openChange = new EventEmitter<>();

    public void dismiss()
    {
        if (open.get())
        {
            open.set(false);
            openChange.emit(false);
        }
    }
}
