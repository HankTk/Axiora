package example.axiora.app.pages.controls.CardExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.ui.AxCard.AxCard;

@Component(
    selector = "app-card-example",
    templateUrl = "card-example.html",
    styleUrl = "card-example.css",
    imports =
    {
        Controls.class,
        AxCard.class
    }
)
public class CardExample
{
}
