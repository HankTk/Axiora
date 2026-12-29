package io.axiora.ui.AxDataGrid;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.OnChanges;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.reactive.Computed;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static io.axiora.reactive.Signals.computed;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-data-grid",
    templateUrl = "ax-data-grid.html",
    styleUrl = "ax-data-grid.css"
)
public class AxDataGrid implements OnChanges
{
    @Input
    public final Signal<String> caption = signal("");

    @Input
    public final Signal<List<String>> columns = signal(List.of());

    @Input
    public final Signal<List<List<String>>> rows = signal(List.of());

    @Input
    public final Signal<String> emptyText = signal("No rows");

    @Input
    public final Signal<String> saveLabel = signal("Save");

    @Input
    public final Signal<String> cancelLabel = signal("Cancel");

    @Input
    public final Signal<Boolean> editable = signal(true);

    @Output
    public final EventEmitter<List<List<String>>> rowsChange = new EventEmitter<>();

    public record Row(int source, List<String> cells) {}
    public record Heading(String name, String direction, String marker) {}
    private record Sort(int index, boolean ascending) {}

    private final Signal<Sort> sort = signal(new Sort(-1, true));
    public final Signal<Integer> editingRow = signal(-1);
    public final Signal<Integer> editingColumn = signal(-1);
    public final Signal<String> draft = signal("");
    public final Computed<String> editingLabel = computed(() ->
    {
        int index = editingColumn.get();
        return index >= 0 && index < columns.get().size() ? columns.get().get(index) : "";
    });
    private List<List<String>> original;

    @Override
    public void onChanges()
    {
        if (original != null && (original != rows.get() || !editable.get()))
        {
            cancel();
        }
        if (sort.get().index() >= columns.get().size())
        {
            sort.set(new Sort(-1, true));
        }
    }

    public final Computed<List<Heading>> headings = computed(() ->
    {
        var order = sort.get();
        var names = columns.get();
        var result = new ArrayList<Heading>();
        for (int i = 0; i < names.size(); i++)
        {
            boolean active = order.index() == i;
            result.add(new Heading(names.get(i),
                    !active ? "none" : order.ascending() ? "ascending" : "descending",
                    !active ? "↕" : order.ascending() ? "↑" : "↓"));
        }
        return List.copyOf(result);
    });

    public final Computed<List<Row>> displayed = computed(() ->
    {
        var data = rows.get();
        var result = new ArrayList<Row>();
        for (int i = 0; i < data.size(); i++)
        {
            result.add(new Row(i, data.get(i)));
        }
        var order = sort.get();
        int column = order.index();
        if (column >= 0 && column < columns.get().size())
        {
            Comparator<Row> byText = Comparator.comparing(row -> row.cells().get(column),
                    String.CASE_INSENSITIVE_ORDER);
            result.sort(order.ascending() ? byText : byText.reversed());
        }
        return List.copyOf(result);
    });

    public void sortBy(int column)
    {
        var previous = sort.get();
        sort.set(new Sort(column, previous.index() != column || !previous.ascending()));
    }

    public void edit(int source, int column)
    {
        if (!editable.get())
        {
            return;
        }
        cancel();
        original = rows.get();
        draft.set(original.get(source).get(column));
        editingColumn.set(column);
        editingRow.set(source);
    }

    public void cancel()
    {
        editingRow.set(-1);
        editingColumn.set(-1);
        original = null;
    }

    public void save()
    {
        // A refresh must not redirect a pending edit to a different record.
        if (original == null || original != rows.get() || !editable.get())
        {
            cancel();
            return;
        }
        int source = editingRow.get();
        var updated = new ArrayList<>(original);
        var cells = new ArrayList<>(updated.get(source));
        cells.set(editingColumn.get(), draft.get());
        updated.set(source, List.copyOf(cells));
        cancel();
        var snapshot = List.copyOf(updated);
        rows.set(snapshot);
        rowsChange.emit(snapshot);
    }
}
