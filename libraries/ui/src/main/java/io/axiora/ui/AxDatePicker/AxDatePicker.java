package io.axiora.ui.AxDatePicker;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.reactive.Computed;
import static io.axiora.reactive.Signals.computed;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.YearMonth;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-date-picker",
    templateUrl = "ax-date-picker.html",
    styleUrl = "ax-date-picker.css"
)
public class AxDatePicker
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<String> value = signal("");

    @Input
    public final Signal<String> placeholder = signal("YYYY-MM-DD");

    @Input
    public final Signal<String> clearLabel = signal("Clear");

    @Input
    public final Signal<Boolean> disabled = signal(false);

    @Input
    public final Signal<List<String>> weekdays = signal(List.of("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"));

    @Output
    public final EventEmitter<String> valueChange = new EventEmitter<>();

    public record Day(String iso, String number) {}

    public final Signal<Boolean> expanded = signal(false);
    public final Signal<YearMonth> month = signal(YearMonth.now());
    public final Computed<List<Day>> days = computed(() ->
    {
        var current = month.get();
        var result = new ArrayList<Day>();
        for (int n = 1; n < current.atDay(1).getDayOfWeek().getValue(); n++)
        {
            result.add(new Day("", ""));
        }
        for (int n = 1; n <= current.lengthOfMonth(); n++)
        {
            result.add(new Day(current.atDay(n).toString(), Integer.toString(n)));
        }
        return List.copyOf(result);
    });

    public void toggle()
    {
        if (!expanded.get())
        {
            month.set(value.get().isEmpty() ? YearMonth.now() : YearMonth.from(LocalDate.parse(value.get())));
        }
        expanded.set(!expanded.get());
    }

    public void previous()
    {
        month.update(m -> m.minusMonths(1));
    }

    public void next()
    {
        month.update(m -> m.plusMonths(1));
    }

    public void choose(String date)
    {
        expanded.set(false);
        value.set(date);
        valueChange.emit(date);
    }
}
