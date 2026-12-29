/*
 * Axiora | UserService.java
 * Owns the user collection, assigns identifiers, and exposes read-only list updates.
 */

package example.axiora.app.features.users;

import io.axiora.async.Background;
import io.axiora.core.Injectable;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletableFuture;
import static io.axiora.reactive.Signals.*;

@Injectable
public final class UserService implements UserDirectory
{
    private final Signal<List<User>> entries = signal(List.of(
        new User(1, "Alex"),
        new User(2, "Sam"),
        new User(3, "Taylor")
    ));
    private int nextId = 4;

    public final Computed<List<User>> users = computed(entries::get);
    public final Computed<Integer> userCount = computed(() -> entries.get().size());

    @Override
    public Computed<List<User>> users()
    {
        return users;
    }

    @Override
    public Computed<Integer> userCount()
    {
        return userCount;
    }

    @Override
    public CompletableFuture<User> findByIdAsync(String id)
    {
        // Capture the immutable snapshot before leaving the UI thread.
        var snapshot = entries.get();
        return Background.submit(() ->
        {
            // Simulate an interruptible storage read so cancellation is visible offline.
            Thread.sleep(750);
            return snapshot.stream()
                    .filter(user -> Integer.toString(user.id()).equals(id))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchElementException("Unknown user: " + id));
        });
    }

    @Override
    public boolean addUser(String input)
    {
        if (input == null || input.isBlank())
        {
            return false;
        }
        List<User> next = new ArrayList<>(entries.get());
        next.add(new User(nextId++, input.strip()));
        entries.set(List.copyOf(next));
        return true;
    }

    @Override
    public void removeUser(User user)
    {
        entries.update(current -> current.stream()
                .filter(item -> item.id() != user.id())
                .toList());
    }

    @Override
    public void clearUsers()
    {
        entries.set(List.of());
    }
}
