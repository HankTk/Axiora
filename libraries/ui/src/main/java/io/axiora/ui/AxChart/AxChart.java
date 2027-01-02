package io.axiora.ui.AxChart;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.IntStream;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-chart",
    templateUrl = "ax-chart.html",
    styleUrl = "ax-chart.css"
)
public class AxChart
{
    public record Item(String label, long value) {}
    public record Bar(Item item, String style, String axis) {}

    public record Slice(Item item, String color, String style, String path) {}

    @Input
    public final Signal<String> type = signal("horizontal");

    @Input
    public final Signal<String> label = signal("Chart");

    @Input
    public final Signal<String> emptyText = signal("No data");

    @Input
    public final Signal<List<Item>> items = signal(List.of());

    public record Series(String name, List<Item> values)
    {
        public Series
        {
            values = List.copyOf(values);
        }
    }

    public record Line(Series source, String style, String points, List<String> markers) {}

    @Input
    public final Signal<List<Series>> series = signal(List.of());

    private final Computed<List<Series>> datasets = new Computed<>(() ->
    {
        if (series.get().isEmpty())
        {
            return items.get().isEmpty() ? List.of() : List.of(new Series(label.get(), items.get()));
        }
        var first = series.get().getFirst().values();
        for (var dataset : series.get())
        {
            var values = dataset.values();
            if (values.size() != first.size() || IntStream.range(0, first.size())
                    .anyMatch(i -> !first.get(i).label().equals(values.get(i).label())))
            {
                throw new IllegalArgumentException("Chart series must use the same labels in the same order");
            }
        }
        return first.isEmpty() ? List.of() : series.get();
    });

    private record Scale(double zero, double range)
    {
        double size(long value)
        {
            return Math.abs((double) value) / range * 100;
        }

        double position(long value)
        {
            return zero + value / range * 100;
        }
    }

    private final Computed<Scale> scale = new Computed<>(() ->
    {
        var stats = datasets.get().stream().flatMap(dataset -> dataset.values().stream())
                .mapToLong(Item::value).summaryStatistics();
        double min = Math.min(0, stats.getMin());
        double max = Math.max(0, stats.getMax());
        double range = Math.max(1, max - min);
        return new Scale(Math.abs(min) / range * 100, range);
    });

    private Bar bar(Item item)
    {
        var axis = scale.get();
        boolean vertical = type.get().equals("vertical");
        String offset = vertical ? "bottom:" : "left:";
        String length = vertical ? "height:" : "width:";
        double start = Math.min(axis.zero(), axis.position(item.value()));
        return new Bar(item, offset + start + "%;" + length + axis.size(item.value()) + "%",
                offset + axis.zero() + "%");
    }

    public final Computed<List<Bar>> bars = new Computed<>(() -> items.get().stream().map(this::bar).toList());

    public record Key(String name, String style) {}
    public record Entry(Key key, Bar bar) {}
    public record Group(String label, List<Entry> entries) {}

    public final Computed<List<Key>> legend = new Computed<>(() ->
    {
        var data = datasets.get();
        return IntStream.range(0, data.size())
                .mapToObj(i -> new Key(data.get(i).name(), "color:" + COLORS[i % COLORS.length]))
                .toList();
    });

    public final Computed<String> baseline = new Computed<>(() -> "bottom:" + scale.get().zero() + "%");

    public final Computed<List<Item>> categories = new Computed<>(() ->
            datasets.get().isEmpty() ? List.of() : datasets.get().getFirst().values());

    public final Computed<List<Group>> groups = new Computed<>(() ->
    {
        var data = datasets.get();
        var keys = legend.get();
        var labels = categories.get();
        return IntStream.range(0, labels.size()).mapToObj(i ->
                new Group(labels.get(i).label(), IntStream.range(0, data.size())
                        .mapToObj(j -> new Entry(keys.get(j), bar(data.get(j).values().get(i))))
                        .toList())).toList();
    });

    public final Computed<String> lineWidth = new Computed<>(() ->
            "min-width:calc(var(--key-width) + " + categories.get().size() * 5 + "rem)");

    public final Computed<List<Line>> lines = new Computed<>(() ->
    {
        var data = datasets.get();
        var axis = scale.get();
        return IntStream.range(0, data.size()).mapToObj(i ->
        {
            var dataset = data.get(i);
            var values = dataset.values();
            var path = new StringJoiner(" ");
            var markers = new ArrayList<String>();
            for (int j = 0; j < values.size(); j++)
            {
                double x = (j + .5) * 100 / values.size();
                double y = axis.position(values.get(j).value());
                path.add(x + "," + (100 - y));
                markers.add("bottom:" + y + "%");
            }
            return new Line(dataset, legend.get().get(i).style(), path.toString(), List.copyOf(markers));
        }).toList();
    });

    private static final String[] COLORS = { "#007765", "#4778b4", "#d58a32", "#825ca8", "#bd5267", "#319ab0" };

    public final Computed<List<Slice>> slices = new Computed<>(() ->
    {
        var data = items.get();
        if (data.stream().anyMatch(item -> item.value() < 0) || data.stream().noneMatch(item -> item.value() > 0))
        {
            return List.of();
        }
        double total = data.stream().mapToDouble(Item::value).sum();
        double sum = 0;
        var result = new ArrayList<Slice>();
        for (int i = 0; i < data.size(); i++)
        {
            var item = data.get(i);
            String color = COLORS[i % COLORS.length];
            double start = sum / total;
            sum += item.value();
            double end = i == data.size() - 1 ? 1 : sum / total;
            result.add(new Slice(item, color, "background-color:" + color, sector(start, end)));
        }
        return List.copyOf(result);
    });

    // Draw clockwise from twelve o'clock. Two arcs also cover a single full-circle slice.
    private static String sector(double start, double end)
    {
        if (end <= start)
        {
            return "";
        }
        String arc = " A50 50 0 0 1 ";
        return "M50 50 L" + rim(start) + arc + rim((start + end) / 2) + arc + rim(end) + " Z";
    }

    private static String rim(double fraction)
    {
        double angle = fraction * 2 * Math.PI;
        return (50 + 50 * Math.sin(angle)) + " " + (50 - 50 * Math.cos(angle));
    }

    public final Computed<Boolean> empty = new Computed<>(() -> switch (type.get())
    {
        case "line", "vertical", "horizontal" -> datasets.get().isEmpty();
        case "pie" -> slices.get().isEmpty();
        default -> items.get().isEmpty();
    });
}
