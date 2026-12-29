package example.axiora.app.pages.controls.BreadcrumbExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.ui.AxBreadcrumb.AxBreadcrumb;
import java.util.List;

@Component(
    selector = "app-breadcrumb-example",
    templateUrl = "breadcrumb-example.html",
    styleUrl = "breadcrumb-example.css",
    imports =
    {
        Controls.class,
        AxBreadcrumb.class
    }
)
public class BreadcrumbExample
{
    public final Computed<List<AxBreadcrumb.Item>> parents;

    public BreadcrumbExample(I18n i18n)
    {
        parents = new Computed<>(() -> List.of(new AxBreadcrumb.Item(i18n.translate("nav.home"), "/"),
                new AxBreadcrumb.Item(i18n.translate("ui.title"), "/ui")));
    }
}
