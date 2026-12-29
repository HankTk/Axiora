package example.axiora.app.pages.controls.DropdownExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxDropdown.AxDropdown;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-dropdown-example",
    templateUrl = "dropdown-example.html",
    styleUrl = "dropdown-example.css",
    imports =
    {
        Controls.class,
        AxDropdown.class
    }
)
public class DropdownExample
{
    public final Signal<String> priority = signal("P2");
    public final List<AxDropdown.Option> options = List.of("P1", "P2", "P3").stream()
            .map(value -> new AxDropdown.Option(value, value)).toList();
}
