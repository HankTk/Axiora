package example.axiora.app.pages.controls;

import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.button.Button;
import io.axiora.ui.checkbox.Checkbox;
import io.axiora.ui.datagrid.DataGrid;
import io.axiora.ui.datepicker.DatePicker;
import io.axiora.ui.dialog.Dialog;
import io.axiora.ui.radiobutton.RadioButton;
import io.axiora.ui.select.Select;
import io.axiora.ui.table.Table;
import io.axiora.ui.tabs.Tabs;
import io.axiora.ui.textfield.TextField;
import io.axiora.ui.treeview.TreeView;
import java.util.ArrayList;
import java.util.List;
import static io.axiora.reactive.Signals.*;

@Component(
    selector = "app-controls",
    templateUrl = "controls.html",
    styleUrl = "controls.css",
    imports = { Button.class, Checkbox.class, Select.class, Table.class, TextField.class,
                RadioButton.class, DatePicker.class, Dialog.class, Tabs.class, TreeView.class, DataGrid.class }
)
public class Controls
{
    public final Signal<String> draft = signal("");
    public final Signal<Boolean> urgentOnly = signal(false);
    public final List<String> priorities = List.of("P1", "P2", "P3");
    public final Signal<String> priority = signal("P2");
    public final Computed<Boolean> blank = computed(() -> draft.get().isBlank());
    public final Computed<List<String>> columns;
    public final Computed<List<List<String>>> rows;
    private final Signal<List<List<String>>> tasks = signal(List.of());

    public final Signal<Integer> tab = signal(0);
    public final Signal<String> level = signal("P2");
    public final Signal<String> due = signal("");
    public final Signal<Boolean> confirming = signal(false);
    public final Signal<String> file = signal("App.java");
    public final List<TreeView.Node> files = List.of(
            new TreeView.Node("app", "app", List.of(
                    new TreeView.Node("App.java", "App.java"),
                    new TreeView.Node("pages", "pages", List.of(
                            new TreeView.Node("Controls.java", "Controls.java"),
                            new TreeView.Node("controls.html", "controls.html"))))));
    public final Computed<List<String>> tabs;
    public final Computed<List<String>> weekdays;
    public final Computed<List<String>> gridColumns;
    private static final List<List<String>> SAMPLE = List.of(
            List.of("Tokyo", "JP"), List.of("Berlin", "DE"), List.of("London", "GB"));
    public final Signal<List<List<String>>> cities = signal(SAMPLE);

    public void askReset()
    {
        confirming.set(true);
    }

    public void reset(boolean accepted)
    {
        if (accepted)
        {
            cities.set(SAMPLE);
        }
    }

    public Controls(I18n i18n)
    {
        tabs = computed(() -> List.of(i18n.translate("ui.tasks"), i18n.translate("ui.inputs"),
                i18n.translate("ui.data")));
        weekdays = computed(() -> List.of(i18n.translate("ui.week").split(",")));
        gridColumns = computed(() -> List.of(i18n.translate("ui.city"), i18n.translate("ui.country")));
        columns = computed(() -> List.of(i18n.translate("ui.task"), i18n.translate("ui.priority")));
        rows = computed(() -> urgentOnly.get()
                ? tasks.get().stream().filter(row -> row.get(1).equals("P1")).toList()
                : tasks.get());
    }

    public void add()
    {
        if (blank.get())
        {
            return;
        }
        var next = new ArrayList<>(tasks.get());
        next.add(List.of(draft.get().strip(), priority.get()));
        tasks.set(List.copyOf(next));
        if (!priority.get().equals("P1"))
        {
            urgentOnly.set(false);
        }
        draft.set("");
    }
}
