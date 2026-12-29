package io.axiora.ui.AxButton;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-button",
    templateUrl = "ax-button.html",
    styleUrl = "ax-button.css"
)
public class AxButton
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> type = signal("button");

    @Input
    public final Signal<String> buttonClass = signal("");

    @Input
    public final Signal<String> iconClass = signal("");

    @Input
    public final Signal<String> ariaLabel = signal(null);

    @Input
    public final Signal<String> variant = signal("");

    @Input
    public final Signal<String> size = signal("");

    @Input
    public final Signal<String> tag = signal("button");

    @Input
    public final Signal<String> href = signal(null);

    @Input
    public final Signal<String> name = signal(null);

    @Input
    public final Signal<String> value = signal(null);

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Input
    public final Signal<Boolean> outline = signal(false);

    @Input
    public final Signal<Boolean> block = signal(false);

    @Input
    public final Signal<Boolean> nowrap = signal(false);

    @Input
    public final Signal<Boolean> toggle = signal(false);

    @Input
    public final Signal<Boolean> active = signal(false);

    @Input
    public final Signal<Boolean> pressed = signal(null);

    @Output
    public final EventEmitter<Void> action = new EventEmitter<>();

    @Output
    public final EventEmitter<Boolean> pressedChange = new EventEmitter<>();

    public final Computed<Boolean> link = new Computed<>(() -> "a".equals(tag.get()));
    public final Computed<Boolean> input = new Computed<>(() -> "input".equals(tag.get()));
    public final Computed<String> destination = new Computed<>(() -> disabled.get() ? null : href.get());
    public final Computed<String> tabIndex = new Computed<>(() -> disabled.get() ? "-1" : null);
    public final Computed<String> plugin = new Computed<>(() -> toggle.get() && !disabled.get() ? "button" : null);
    public final Computed<Boolean> state = new Computed<>(() ->
            toggle.get() && pressed.get() == null ? Boolean.FALSE : pressed.get());
    public final Computed<String> classes = new Computed<>(() ->
    {
        String base = buttonClass.get().strip();
        String style = variant.get();
        if (!style.isBlank() || base.isEmpty() && (!size.get().isBlank() || outline.get() || toggle.get()))
        {
            if (style.isBlank()) style = "primary";
            String prefix = outline.get() && !style.equals("link") ? "btn-outline-" : "btn-";
            base = "btn " + prefix + style + (base.isEmpty() ? "" : " " + base);
        }
        if (base.isEmpty()) base = "ax-default";
        if (size.get().equals("sm") || size.get().equals("lg")) base += " btn-" + size.get();
        if (block.get()) base += " w-100";
        if (nowrap.get()) base += " text-nowrap";
        if (active.get() || Boolean.TRUE.equals(pressed.get())) base += " active";
        if (link.get() && disabled.get()) base += " disabled";
        return base;
    });

    private boolean managed;

    public void connected()
    {
        managed = true;
    }

    public void activate()
    {
        if (disabled.get()) return;
        if (toggle.get() && !managed) setPressed(!Boolean.TRUE.equals(pressed.get()));
        action.emit(null);
    }

    public void setPressed(boolean next)
    {
        if (toggle.get() && !disabled.get() && next != Boolean.TRUE.equals(pressed.get()))
        {
            pressed.set(next);
            pressedChange.emit(next);
        }
    }
}
