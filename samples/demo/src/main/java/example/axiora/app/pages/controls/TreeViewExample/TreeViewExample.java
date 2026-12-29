package example.axiora.app.pages.controls.TreeViewExample;

import example.axiora.app.pages.controls.Controls;
import io.axiora.core.Component;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxTreeView.AxTreeView;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "app-tree-view-example",
    templateUrl = "tree-view-example.html",
    styleUrl = "tree-view-example.css",
    imports =
    {
        Controls.class,
        AxTreeView.class
    }
)
public class TreeViewExample
{
    public final Signal<String> file = signal("Controls.java");
    public final List<AxTreeView.Node> files = List.of(new AxTreeView.Node("controls", "controls", List.of(
            new AxTreeView.Node("Controls.java", "Controls.java"),
            new AxTreeView.Node("controls.html", "controls.html"))));
}
