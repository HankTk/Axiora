package io.axiora.ui.AxDropdown;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.OnChanges;
import io.axiora.core.Output;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.List;
import java.util.UUID;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-dropdown",
    templateUrl = "ax-dropdown.html",
    styleUrl = "ax-dropdown.css"
)
public class AxDropdown implements OnChanges
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<List<Option>> options = signal(List.of());

    @Input
    public final Signal<String> selected = signal("");

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Output
    public final EventEmitter<String> selectedChange = new EventEmitter<>();

    public record Option(String value, String label, boolean disabled)
    {
        public Option(String value, String label)
        {
            this(value, label, false);
        }
    }

    public final String menuId = "ax-dropdown-" + UUID.randomUUID();
    public final Signal<Boolean> open = signal(false);
    public final Computed<Boolean> unavailable = new Computed<>(() ->
            disabled.get() || options.get().stream().allMatch(Option::disabled));
    public final Computed<String> caption = new Computed<>(() -> options.get().stream()
            .filter(option -> option.value().equals(selected.get()))
            .map(option -> label.get().isBlank() ? option.label() : label.get() + " · " + option.label())
            .findFirst().orElseGet(label::get));

    @Override
    public void onChanges()
    {
        if (unavailable.get())
        {
            open.set(false);
        }
    }

    public void toggle()
    {
        open.set(!unavailable.get() && !open.get());
    }

    public void choose(int index)
    {
        if (!open.get() || unavailable.get() || index < 0 || index >= options.get().size())
        {
            return;
        }
        Option option = options.get().get(index);
        if (!option.disabled())
        {
            open.set(false);
            if (!option.value().equals(selected.get()))
            {
                selected.set(option.value());
                selectedChange.emit(option.value());
            }
        }
    }
}
