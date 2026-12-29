package example.axiora.app.pages.controls.ListGroupExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxListGroup.AxListGroup;

@Component(
    selector = "app-list-group-example",
    templateUrl = "list-group-example.html",
    styleUrl = "list-group-example.css",
    imports =
    {
        Controls.class,
        AxListGroup.class
    }
)
public class ListGroupExample
{
}
