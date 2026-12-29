package example.axiora.app.pages.controls.ScrollspyExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.ui.AxScrollspy.AxScrollspy;
import java.util.List;

@Component(
    selector = "app-scrollspy-example",
    templateUrl = "scrollspy-example.html",
    styleUrl = "scrollspy-example.css",
    imports =
    {
        Controls.class,
        AxScrollspy.class
    }
)
public class ScrollspyExample
{
    public final Computed<List<AxScrollspy.Section>> items;

    public ScrollspyExample(I18n i18n)
    {
        items = new Computed<>(() -> List.of("tasks", "inputs", "data").stream()
                .map(key -> new AxScrollspy.Section(i18n.translate("ui." + key),
                        i18n.translate("ui.chapter." + key))).toList());
    }
}
