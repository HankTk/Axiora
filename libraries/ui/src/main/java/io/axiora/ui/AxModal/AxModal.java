package io.axiora.ui.AxModal;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.List;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-modal",
    templateUrl = "ax-modal.html",
    styleUrl = "ax-modal.css"
)
public class AxModal
{
    @Input
    public final Signal<String> modalId = signal("");

    @Input
    public final Signal<String> labelledBy = signal(null);

    @Input
    public final Signal<String> label = signal(null);

    @Input
    public final Signal<String> describedBy = signal(null);

    @Input
    public final Signal<String> size = signal("");

    @Input
    public final Signal<String> fullscreen = signal("");

    @Input
    public final Signal<String> backdrop = signal("true");

    @Input
    public final Signal<String> dialogClass = signal("");

    @Input
    public final Signal<Boolean> open = signal(false);

    @Input
    public final Signal<Boolean> centered = signal(false);

    @Input
    public final Signal<Boolean> scrollable = signal(false);

    @Input
    public final Signal<Boolean> fade = signal(true);

    @Input
    public final Signal<Boolean> keyboard = signal(true);

    @Input
    public final Signal<Boolean> focus = signal(true);

    @Output
    public final EventEmitter<Boolean> openChange = new EventEmitter<>();

    @Output
    public final EventEmitter<Void> shown = new EventEmitter<>();

    @Output
    public final EventEmitter<Void> hidden = new EventEmitter<>();

    @Output
    public final EventEmitter<Void> hidePrevented = new EventEmitter<>();

    private final String generatedId = "ax-modal-" + UUID.randomUUID();
    public final Computed<String> id = new Computed<>(() -> modalId.get().isBlank() ? generatedId : modalId.get());
    public final Computed<String> classes = new Computed<>(() ->
    {
        String result = "modal-dialog";
        if (centered.get()) result += " modal-dialog-centered";
        if (scrollable.get()) result += " modal-dialog-scrollable";
        if (List.of("sm", "lg", "xl").contains(size.get())) result += " modal-" + size.get();
        String screen = fullscreen.get();
        if (screen.equals("always") || screen.equals("true")) result += " modal-fullscreen";
        else if (List.of("sm", "md", "lg", "xl", "xxl").contains(screen)) result += " modal-fullscreen-" + screen + "-down";
        return dialogClass.get().isBlank() ? result : result + " " + dialogClass.get();
    });

    public void sync(boolean visible)
    {
        if (open.get() != visible)
        {
            open.set(visible);
            openChange.emit(visible);
        }
    }

    public void didShow()
    {
        sync(true);
        shown.emit(null);
    }

    public void didHide()
    {
        sync(false);
        hidden.emit(null);
    }

    public void prevented()
    {
        hidePrevented.emit(null);
    }
}
