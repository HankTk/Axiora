package example.axiora.app.pages.controls.CarouselExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.ui.AxCarousel.AxCarousel;
import java.util.List;

@Component(
    selector = "app-carousel-example",
    templateUrl = "carousel-example.html",
    styleUrl = "carousel-example.css",
    imports =
    {
        Controls.class,
        AxCarousel.class
    }
)
public class CarouselExample
{
    public final Computed<List<AxCarousel.Slide>> items;

    public CarouselExample(I18n i18n)
    {
        items = new Computed<>(() -> List.of("tasks", "inputs", "data").stream()
                .map(key -> new AxCarousel.Slide(i18n.translate("ui." + key),
                        i18n.translate("ui.summary." + key))).toList());
    }
}
