package example.axiora.app.pages.controls.AlertExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxAlert.AxAlert;

@Component(
    selector = "app-alert-example",
    templateUrl = "alert-example.html",
    styleUrl = "alert-example.css",
    imports =
    {
        Controls.class,
        AxAlert.class
    }
)
public class AlertExample
{
}
