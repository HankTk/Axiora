package example.axiora.app.pages.controls.PaginationExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxPagination.AxPagination;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-pagination-example",
    templateUrl = "pagination-example.html",
    styleUrl = "pagination-example.css",
    imports =
    {
        Controls.class,
        AxPagination.class
    }
)
public class PaginationExample
{
    public final Signal<Integer> page = signal(1);
}
