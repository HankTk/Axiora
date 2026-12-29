package example.axiora.app.pages.controls.PlaceholderExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxPlaceholder.AxPlaceholder;

@Component(
    selector = "app-placeholder-example",
    templateUrl = "placeholder-example.html",
    styleUrl = "placeholder-example.css",
    imports =
    {
        Controls.class,
        AxPlaceholder.class
    }
)
public class PlaceholderExample
{
}
