/*
 * Axiora | Playground.java
 * Keeps the counter value in a view service across page transitions.
 */

package example.axiora.app.pages.playground;

import example.axiora.app.features.counter.Counter;
import example.axiora.app.features.users.list.UserList;
import io.axiora.core.Component;
import io.axiora.core.Injectable;
import io.axiora.reactive.Signal;

@Component(
    selector = "app-playground",
    templateUrl = "playground.html",
    styleUrl = "playground.css",
    imports =
    {
        Counter.class,
        UserList.class
    }
)
public class Playground
{
    @Injectable
    public static class State
    {
        private final Signal<Integer> count = new Signal<>(0);
    }

    public final Signal<Integer> count;

    public Playground(State state)
    {
        count = state.count;
    }
}
