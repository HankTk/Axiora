package example.axiora.app.pages.controls.TabsExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxTabs.AxTabs;
import java.util.List;

@Component(
    selector = "app-tabs-example",
    templateUrl = "tabs-example.html",
    styleUrl = "tabs-example.css",
    imports =
    {
        Controls.class,
        AxTabs.class
    }
)
public class TabsExample
{
    public final List<String> items = List.of("P1", "P2", "P3");
}
