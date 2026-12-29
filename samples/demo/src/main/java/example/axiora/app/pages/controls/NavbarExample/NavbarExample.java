package example.axiora.app.pages.controls.NavbarExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxNavbar.AxNavbar;

@Component(
    selector = "app-navbar-example",
    templateUrl = "navbar-example.html",
    styleUrl = "navbar-example.css",
    imports =
    {
        Controls.class,
        AxNavbar.class
    }
)
public class NavbarExample
{
}
