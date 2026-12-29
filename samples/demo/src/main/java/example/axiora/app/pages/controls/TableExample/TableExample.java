package example.axiora.app.pages.controls.TableExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxTable.AxTable;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-table-example",
    templateUrl = "table-example.html",
    styleUrl = "table-example.css",
    imports =
    {
        Controls.class,
        AxTable.class
    }
)
public class TableExample
{
    public final Signal<List<List<String>>> cities = signal(List.of(
            List.of("Tokyo", "JP"), List.of("Berlin", "DE"), List.of("London", "GB")));
    public final Computed<List<String>> columns;

    public TableExample(I18n i18n)
    {
        columns = new Computed<>(() -> List.of(i18n.translate("ui.city"), i18n.translate("ui.country")));
    }
}
