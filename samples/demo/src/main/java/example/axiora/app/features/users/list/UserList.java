/*
 * Axiora | UserList.java
 * Manages the input field and delegates user operations to the injected service.
 */

package example.axiora.app.features.users.list;

import example.axiora.app.features.users.User;
import example.axiora.app.features.users.UserDirectory;
import io.axiora.core.Component;
import io.axiora.forms.FormControl;
import io.axiora.forms.FormGroup;
import io.axiora.forms.Validators;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxBadge.AxBadge;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxPagination.AxPagination;
import io.axiora.ui.AxCard.AxCard;
import io.axiora.ui.AxListGroup.AxListGroup;
import io.axiora.ui.AxTextField.AxTextField;
import java.util.List;

@Component(
    imports =
    {
        AxCard.class,
        AxListGroup.class,
        AxBadge.class,
        AxButton.class,
        AxPagination.class,
        AxTextField.class
    },
    selector = "app-user-list",
    templateUrl = "user-list.html",
    styleUrl = "user-list.css"
)
public class UserList
{
    private static final int PAGE_SIZE = 5;
    private final UserDirectory directory;

    public final FormControl<String> name = new FormControl<>("", Validators.required());
    public final FormGroup form = new FormGroup(name);
    public final Signal<String> newUser = name.value;
    public final Computed<Boolean> canAdd = form.valid;
    public final Computed<List<User>> users;
    public final Computed<Integer> userCount;
    public final Signal<Integer> page = new Signal<>(1);
    public final Computed<Integer> pageCount;
    public final Computed<List<User>> visibleUsers;

    public UserList(UserDirectory directory)
    {
        this.directory = directory;
        users = directory.users();
        userCount = directory.userCount();
        pageCount = new Computed<>(() -> Math.ceilDiv(userCount.get(), PAGE_SIZE));
        visibleUsers = new Computed<>(() ->
        {
            List<User> all = users.get();
            int last = Math.max(1, Math.ceilDiv(all.size(), PAGE_SIZE));
            int start = (Math.clamp(page.get(), 1, last) - 1) * PAGE_SIZE;
            return all.subList(start, start + Math.min(PAGE_SIZE, all.size() - start));
        });
    }

    public void editName(String value)
    {
        name.input(value);
    }

    public void touchName()
    {
        name.markAsTouched();
    }

    public void addUser()
    {
        if (form.validate() && directory.addUser(newUser.get()))
        {
            page.set(pageCount.get());
            form.reset();
        }
    }

    public void removeUser(User user)
    {
        directory.removeUser(user);
        page.set(Math.clamp(page.get(), 1, Math.max(1, pageCount.get())));
    }

    public void clearUsers()
    {
        directory.clearUsers();
        page.set(1);
    }
}
