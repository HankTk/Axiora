package example.axiora.app.pages.controls.ChartExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxChart.AxChart;
import io.axiora.ui.AxChart.AxChart.Item;
import io.axiora.ui.AxCheckbox.AxCheckbox;
import io.axiora.ui.AxChart.AxChart.Series;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.IntStream;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-chart-example",
    templateUrl = "chart-example.html",
    imports = { Controls.class, AxChart.class, AxCheckbox.class }
)
public class ChartExample
{
    public final Signal<String> type = signal("horizontal");
    public final Signal<Boolean> grouped = signal(true);
    public final Computed<String> title = new Computed<>(() ->
            switch (type.get())
            {
                case "pie" -> "ui.chart.total";
                case "line" -> "ui.chart.trend";
                default -> grouped.get() ? "ui.chart.trend" : "ui.chart.title";
            });

    public void select(String name)
    {
        type.set(name);
    }

    public final Signal<Boolean> previous = signal(false);
    public final Computed<List<Series>> trends = new Computed<>(() ->
    {
        if (!type.get().equals("line") && !grouped.get())
        {
            return List.of();
        }
        var end = YearMonth.now();
        int offset = previous.get() ? 0 : 1;
        return List.of(
                trend("Tokyo", end, offset, 60, 80, 72, 105, 96, 120, 156),
                trend("Berlin", end, offset, 85, 68, 98, 78, 84, 96, 84),
                trend("London", end, offset, 42, 58, 54, 66, 92, 84, 108));
    });

    private static Series trend(String city, YearMonth end, int offset, long... values)
    {
        return new Series(city, IntStream.range(offset, offset + 6)
                .mapToObj(i -> new Item(end.minusMonths(values.length - 1 - i).toString(), values[i]))
                .toList());
    }

    public final Computed<List<Item>> cities = new Computed<>(() ->
    {
        if (type.get().equals("pie"))
        {
            return previous.get()
                    ? List.of(new Item("Tokyo", 120), new Item("Berlin", 96), new Item("London", 84))
                    : List.of(new Item("Tokyo", 156), new Item("Berlin", 84), new Item("London", 108));
        }
        return previous.get()
            ? List.of(new Item("Tokyo", 24), new Item("Berlin", 12), new Item("London", -8))
            : List.of(new Item("Tokyo", 36), new Item("Berlin", -12), new Item("London", 24));
    });
}
