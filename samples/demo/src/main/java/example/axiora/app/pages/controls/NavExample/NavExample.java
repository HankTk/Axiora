package example.axiora.app.pages.controls.NavExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxNav.AxNav;

@Component(
    selector = "app-nav-example",
    templateUrl = "nav-example.html",
    styleUrl = "nav-example.css",
    imports =
    {
        Controls.class,
        AxNav.class
    }
)
public class NavExample
{
}
