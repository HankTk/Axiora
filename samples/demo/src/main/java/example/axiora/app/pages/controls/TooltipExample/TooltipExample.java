package example.axiora.app.pages.controls.TooltipExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxTooltip.AxTooltip;

@Component(
    selector = "app-tooltip-example",
    templateUrl = "tooltip-example.html",
    styleUrl = "tooltip-example.css",
    imports =
    {
        Controls.class,
        AxTooltip.class,
        AxButton.class
    }
)
public class TooltipExample
{
}
