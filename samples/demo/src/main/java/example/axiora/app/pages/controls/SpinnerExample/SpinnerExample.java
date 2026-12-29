package example.axiora.app.pages.controls.SpinnerExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxSpinner.AxSpinner;

@Component(
    selector = "app-spinner-example",
    templateUrl = "spinner-example.html",
    styleUrl = "spinner-example.css",
    imports =
    {
        Controls.class,
        AxSpinner.class
    }
)
public class SpinnerExample
{
}
