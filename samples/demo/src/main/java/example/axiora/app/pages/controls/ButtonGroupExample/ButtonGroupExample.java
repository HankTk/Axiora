package example.axiora.app.pages.controls.ButtonGroupExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxButtonGroup.AxButtonGroup;

@Component(
    selector = "app-button-group-example",
    templateUrl = "button-group-example.html",
    styleUrl = "button-group-example.css",
    imports =
    {
        Controls.class,
        AxButtonGroup.class,
        AxButton.class
    }
)
public class ButtonGroupExample
{
}
