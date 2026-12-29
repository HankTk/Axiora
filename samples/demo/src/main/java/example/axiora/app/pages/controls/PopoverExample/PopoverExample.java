package example.axiora.app.pages.controls.PopoverExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxPopover.AxPopover;

@Component(
    selector = "app-popover-example",
    templateUrl = "popover-example.html",
    styleUrl = "popover-example.css",
    imports =
    {
        Controls.class,
        AxPopover.class
    }
)
public class PopoverExample
{
}
