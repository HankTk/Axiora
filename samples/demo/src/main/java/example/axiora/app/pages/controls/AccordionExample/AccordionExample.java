package example.axiora.app.pages.controls.AccordionExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.ui.AxAccordion.AxAccordion;
import java.util.List;

@Component(
    selector = "app-accordion-example",
    templateUrl = "accordion-example.html",
    styleUrl = "accordion-example.css",
    imports =
    {
        Controls.class,
        AxAccordion.class
    }
)
public class AccordionExample
{
    public final Computed<List<AxAccordion.Item>> items;

    public AccordionExample(I18n i18n)
    {
        items = new Computed<>(() -> List.of("P1", "P2", "P3").stream()
                .map(key -> new AxAccordion.Item(key, i18n.translate("ui.guide." + key))).toList());
    }
}
