package example.axiora.app.pages.controls.DatePickerExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxDatePicker.AxDatePicker;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-date-picker-example",
    templateUrl = "date-picker-example.html",
    styleUrl = "date-picker-example.css",
    imports =
    {
        Controls.class,
        AxDatePicker.class
    }
)
public class DatePickerExample
{
    public final Signal<String> date = signal("");
    public final Computed<List<String>> weekdays;

    public DatePickerExample(I18n i18n)
    {
        weekdays = new Computed<>(() -> List.of(i18n.translate("ui.week").split(",")));
    }
}
