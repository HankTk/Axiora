package example.axiora.app.pages.controls.CombinedExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxAccordion.AxAccordion;
import io.axiora.ui.AxAlert.AxAlert;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxCarousel.AxCarousel;
import io.axiora.ui.AxCheckbox.AxCheckbox;
import io.axiora.ui.AxCollapse.AxCollapse;
import io.axiora.ui.AxDataGrid.AxDataGrid;
import io.axiora.ui.AxDatePicker.AxDatePicker;
import io.axiora.ui.AxDialog.AxDialog;
import io.axiora.ui.AxDropdown.AxDropdown;
import io.axiora.ui.AxOffcanvas.AxOffcanvas;
import io.axiora.ui.AxPopover.AxPopover;
import io.axiora.ui.AxRadioButton.AxRadioButton;
import io.axiora.ui.AxScrollspy.AxScrollspy;
import io.axiora.ui.AxSelect.AxSelect;
import io.axiora.ui.AxTable.AxTable;
import io.axiora.ui.AxTabs.AxTabs;
import io.axiora.ui.AxTextField.AxTextField;
import io.axiora.ui.AxToast.AxToast;
import io.axiora.ui.AxTreeView.AxTreeView;
import java.util.ArrayList;
import java.util.List;
import static io.axiora.reactive.Signals.*;

@Component(
    selector = "app-combined-example",
    templateUrl = "combined-example.html",
    styleUrl = "combined-example.css",
    imports =
    {
        AxAccordion.class,
        AxAlert.class,
        AxButton.class,
        Controls.class,
        AxCarousel.class,
        AxCheckbox.class,
        AxCollapse.class,
        AxDataGrid.class,
        AxDatePicker.class,
        AxDialog.class,
        AxDropdown.class,
        AxOffcanvas.class,
        AxPopover.class,
        AxRadioButton.class,
        AxScrollspy.class,
        AxSelect.class,
        AxTable.class,
        AxTabs.class,
        AxTextField.class,
        AxToast.class,
        AxTreeView.class
    }
)
public class CombinedExample
{
    public final Signal<String> draft = signal("");
    public final Signal<Boolean> showNotice = signal(false);
    public final Signal<String> lastTask = signal("");
    public final Signal<Integer> additions = signal(0);
    public final Signal<Boolean> urgentOnly = signal(false);
    public final List<String> priorities = List.of("P1", "P2", "P3");
    public final List<AxDropdown.Option> priorityOptions = priorities.stream()
            .map(value -> new AxDropdown.Option(value, value)).toList();
    public final Computed<List<AxAccordion.Item>> guide;
    public final Signal<Integer> section = signal(-1);
    public final Signal<Boolean> editingDraft = signal(false);
    public final Signal<String> priority = signal("P2");
    public final Computed<Boolean> blank = computed(() -> draft.get().isBlank());
    public final Computed<List<String>> columns;
    public final Computed<List<List<String>>> rows;
    private final Signal<List<List<String>>> tasks = signal(List.of());

    public final Signal<Integer> tab = signal(0);
    public final Signal<Integer> topic = signal(0);
    public final Signal<Boolean> helpOpen = signal(false);
    public final Computed<List<AxCarousel.Slide>> slides;
    public final Computed<List<AxScrollspy.Section>> chapters;
    private static final List<String> TOPICS = List.of("tasks", "inputs", "data");
    public final Signal<String> level = signal("P2");
    public final Signal<String> due = signal("");
    public final Signal<Boolean> confirming = signal(false);
    public final Signal<String> file = signal("App.java");
    public final List<AxTreeView.Node> files = List.of(
            new AxTreeView.Node("app", "app", List.of(
                    new AxTreeView.Node("App.java", "App.java"),
                    new AxTreeView.Node("pages", "pages", List.of(
                            new AxTreeView.Node("Controls.java", "Controls.java"),
                            new AxTreeView.Node("combined-example.html", "controls.html"))))));
    public final Computed<List<String>> tabs;
    public final Computed<List<String>> weekdays;
    public final Computed<List<String>> gridColumns;
    private static final List<List<String>> SAMPLE = List.of(
            List.of("Tokyo", "JP"), List.of("Berlin", "DE"), List.of("London", "GB"));
    public final Signal<List<List<String>>> cities = signal(SAMPLE);

    public void showHelp()
    {
        helpOpen.set(true);
    }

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

    public CombinedExample(I18n i18n)
    {
        tabs = computed(() -> List.of(i18n.translate("ui.tasks"), i18n.translate("ui.inputs"),
                i18n.translate("ui.data"), i18n.translate("ui.settings"), i18n.translate("ui.tour")));
        slides = computed(() -> TOPICS.stream().map(key -> new AxCarousel.Slide(
                i18n.translate("ui." + key), i18n.translate("ui.summary." + key))).toList());
        chapters = computed(() -> TOPICS.stream().map(key -> new AxScrollspy.Section(
                i18n.translate("ui." + key), i18n.translate("ui.chapter." + key))).toList());
        guide = computed(() -> priorities.stream()
                .map(value -> new AxAccordion.Item(value, i18n.translate("ui.guide." + value))).toList());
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
        String task = draft.get().strip();
        next.add(List.of(task, priority.get()));
        tasks.set(List.copyOf(next));
        if (!priority.get().equals("P1"))
        {
            urgentOnly.set(false);
        }
        draft.set("");
        lastTask.set(task);
        additions.update(count -> count + 1);
        showNotice.set(true);
    }
}
