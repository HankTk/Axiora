package io.axiora.ui.AxNav;

import io.axiora.core.Component;
import io.axiora.core.Input;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-nav",
    templateUrl = "ax-nav.html",
    styleUrl = "ax-nav.css"
)
public class AxNav
{
    @Input
    public final Signal<String> label = signal("Navigation");

    @Input
    public final Signal<String> variant = signal("");

    @Input
    public final Signal<String> alignment = signal("start");

    @Input
    public final Signal<Boolean> fill = signal(false);

    @Input
    public final Signal<Boolean> justified = signal(false);

    @Input
    public final Signal<Boolean> vertical = signal(false);

    public final Computed<String> classes = new Computed<>(() ->
            styles(variant.get(), alignment.get(), fill.get(), justified.get(), vertical.get()));

    public static String styles(String variant, String alignment, boolean fill, boolean justified, boolean vertical)
    {
        String classes = "nav";
        if (variant.equals("tabs") || variant.equals("pills") || variant.equals("underline"))
        {
            classes += " nav-" + variant;
        }
        if (vertical) classes += " flex-column";
        if (justified) classes += " nav-justified";
        else if (fill) classes += " nav-fill";
        if (alignment.equals("center") || alignment.equals("end"))
        {
            classes += " justify-content-" + alignment;
        }
        return classes;
    }
}
