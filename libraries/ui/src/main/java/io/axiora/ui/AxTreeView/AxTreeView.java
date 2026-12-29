package io.axiora.ui.AxTreeView;

import io.axiora.core.Component;
import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.reactive.Computed;
import static io.axiora.reactive.Signals.computed;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "ax-tree-view",
    templateUrl = "ax-tree-view.html",
    styleUrl = "ax-tree-view.css"
)
public class AxTreeView
{
    @Input
    public final Signal<String> label = signal("");

    @Input
    public final Signal<List<Node>> nodes = signal(List.of());

    @Input
    public final Signal<String> selected = signal("");

    @Output
    public final EventEmitter<String> selectedChange = new EventEmitter<>();

    /** IDs must be unique across the tree. */
    public record Node(String id, String label, List<Node> children)
    {
        public Node
        {
            children = List.copyOf(children);
        }

        public Node(String id, String label)
        {
            this(id, label, List.of());
        }
    }

    public record Entry(Node node, String indent, boolean branch, boolean expanded) {}

    private final Signal<Set<String>> expanded = signal(Set.of());
    public final Computed<List<Entry>> visible = computed(() ->
    {
        var result = new ArrayList<Entry>();
        append(nodes.get(), 0, expanded.get(), result);
        return List.copyOf(result);
    });

    private static void append(List<Node> nodes, int depth, Set<String> open, List<Entry> result)
    {
        for (Node node : nodes)
        {
            boolean branch = !node.children().isEmpty();
            boolean show = branch && open.contains(node.id());
            result.add(new Entry(node, "padding-left:" + depth * 20 + "px", branch, show));
            if (show)
            {
                append(node.children(), depth + 1, open, result);
            }
        }
    }

    public void toggle(String id)
    {
        var next = new HashSet<>(expanded.get());
        if (!next.add(id))
        {
            next.remove(id);
        }
        expanded.set(Set.copyOf(next));
    }

    public void select(String id)
    {
        selected.set(id);
        selectedChange.emit(id);
    }
}
