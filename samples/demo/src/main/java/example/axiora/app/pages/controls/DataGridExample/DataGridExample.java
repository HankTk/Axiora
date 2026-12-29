package example.axiora.app.pages.controls.DataGridExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxDataGrid.AxDataGrid;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-data-grid-example",
    templateUrl = "data-grid-example.html",
    styleUrl = "data-grid-example.css",
    imports =
    {
        Controls.class,
        AxDataGrid.class
    }
)
public class DataGridExample
{
    public final Signal<List<List<String>>> cities = signal(List.of(
            List.of("Tokyo", "JP"), List.of("Berlin", "DE"), List.of("London", "GB")));
    public final Computed<List<String>> columns;

    public DataGridExample(I18n i18n)
    {
        columns = new Computed<>(() -> List.of(i18n.translate("ui.city"), i18n.translate("ui.country")));
    }
}
