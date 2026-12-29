package example.axiora;

import io.axiora.core.Component;
import io.axiora.core.ComponentFixture;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxButtonGroup.AxButtonGroup;
import io.axiora.ui.AxCard.AxCard;
import io.axiora.ui.AxListGroup.AxListGroup;
import io.axiora.ui.AxPlaceholder.AxPlaceholder;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

/** Exercises projected bindings in a WebView without Bootstrap or demo styles. */
@Component(
    selector = "test-containers",
    templateUrl = "containers.html",
    imports =
    {
        AxCard.class,
        AxListGroup.class,
        AxButtonGroup.class,
        AxButton.class,
        AxPlaceholder.class
    }
)
public class ContainerSmoke
{
    public final Signal<String> heading = signal("Tasks");
    public final Signal<List<String>> items = signal(List.of("First", "Second"));
    public final Signal<Boolean> locked = signal(true);
    public final Signal<Boolean> vertical = signal(false);
    public final Signal<Integer> width = signal(120);

    public void reverse()
    {
        items.set(items.get().reversed());
    }

    public void clear()
    {
        items.set(List.of());
    }

    static void verify()
    {
        try (var page = ComponentFixture.mount(ContainerSmoke.class))
        {
            page.assertText(".card .card-title", "Tasks");
            page.assertText(".card .list-group-numbered li:first-child", "First");
            page.assertAttribute(".btn-group", "aria-label", "Actions");
            page.assertAttribute(".placeholder", "style", "width: 100%");
            page.click(".btn-group button");
            page.assertText("li:first-child", "First");
            page.update(parent ->
            {
                parent.locked.set(false);
                parent.vertical.set(true);
                parent.heading.set("Updated");
                parent.width.set(-10);
            });
            page.assertText(".card-title", "Updated");
            page.assertAttribute(".placeholder", "style", "width: 0%");
            page.click(".btn-group-vertical button");
            page.assertText("li:first-child", "Second");
            page.click("ax-button:last-child button");
            if (!Boolean.TRUE.equals(page.evaluate("""
                    !document.querySelector('li, .placeholder-glow, .btn-group') &&
                    getComputedStyle(document.querySelector('fieldset')).flexDirection === 'column'
                    """)))
            {
                throw new AssertionError("Projected list, group orientation or placeholder state did not update");
            }
        }
    }
}
