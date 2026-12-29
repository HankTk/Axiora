/*
 * Axiora | ExpressionsTest.java
 * Tests expression evaluation, event dispatch, and model updates.
 */

package io.axiora.template;

import io.axiora.reactive.Signal;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

class ExpressionsTest
{
    public static class Controller
    {
        public final Signal<Integer> count = signal(2);
        public final Signal<String> name = signal("");
        public final Signal<List<User>> users = signal(List.of(new User("Sam")));
        public String removed;

        public void add()
        {
            count.update(n -> n + 1);
        }
        public void remove(User user)
        {
            removed = user.name();
        }
    }

    public record User(String name)
    {
    }

    @Test
    void evaluatesSignalsComparisonsAndRecords()
    {
        Controller controller = new Controller();
        BindingContext context = new BindingContext(controller);
        assertEquals(2, Expressions.compile("count()").evaluate(context));
        assertEquals(true, Expressions.compile("count() >= 2 && !users().isEmpty()").evaluate(context));
        assertEquals(true, Expressions.compile("false || name().isBlank()").evaluate(context));
        assertEquals(1, Expressions.compile("users().size()").evaluate(context));
        BindingContext child = context.child(Map.of("user", new User("Alex")));
        assertEquals("Alex", Expressions.compile("user.name").evaluate(child));
    }

    @Test
    void dispatchesJavaActionsAndUpdatesModel()
    {
        Controller controller = new Controller();
        BindingContext context = new BindingContext(controller);
        Expressions.compileAction("add()").invoke(context);
        assertEquals(3, controller.count.get());
        Expressions.compileAction("remove(user)").invoke(context.child(Map.of("user", new User("Alex"))));
        assertEquals("Alex", controller.removed);
        context.stringModel("name").set("New name");
        assertEquals("New name", controller.name.get());
    }

    @Test
    void rejectsArbitraryMethodCallsInExpressions()
    {
        BindingContext context = new BindingContext(new Controller());
        assertThrows(IllegalArgumentException.class, () -> Expressions.compile("add()").evaluate(context));
        assertThrows(IllegalArgumentException.class, () -> Expressions.compile("users().getClass()").evaluate(context));
    }
}
