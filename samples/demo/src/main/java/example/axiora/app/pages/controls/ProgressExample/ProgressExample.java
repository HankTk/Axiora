package example.axiora.app.pages.controls.ProgressExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxProgress.AxProgress;

@Component(
    selector = "app-progress-example",
    templateUrl = "progress-example.html",
    styleUrl = "progress-example.css",
    imports =
    {
        Controls.class,
        AxProgress.class
    }
)
public class ProgressExample
{
}
