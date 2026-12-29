package example.axiora.app.pages.controls.BadgeExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxBadge.AxBadge;

@Component(
    selector = "app-badge-example",
    templateUrl = "badge-example.html",
    styleUrl = "badge-example.css",
    imports =
    {
        Controls.class,
        AxBadge.class
    }
)
public class BadgeExample
{
}
