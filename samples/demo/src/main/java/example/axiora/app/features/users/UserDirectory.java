/*
 * Axiora | UserDirectory.java
 * Defines the reactive user list and the operations available to its consumers.
 */

package example.axiora.app.features.users;

import io.axiora.reactive.Computed;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface UserDirectory
{
    Computed<List<User>> users();
    Computed<Integer> userCount();
    CompletableFuture<User> findByIdAsync(String id);
    boolean addUser(String input);
    void removeUser(User user);
    void clearUsers();
}
