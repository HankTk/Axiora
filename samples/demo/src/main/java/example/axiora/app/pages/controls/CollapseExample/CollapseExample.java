package example.axiora.app.pages.controls.CollapseExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxCollapse.AxCollapse;

@Component(
    selector = "app-collapse-example",
    templateUrl = "collapse-example.html",
    styleUrl = "collapse-example.css",
    imports =
    {
        Controls.class,
        AxCollapse.class
    }
)
public class CollapseExample
{
}
