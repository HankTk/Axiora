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
import io.axiora.ui.button.Button;
import io.axiora.ui.textfield.TextField;
import java.util.List;

@Component(
    imports = { Button.class, TextField.class },
    selector = "app-user-list",
    templateUrl = "user-list.html",
    styleUrl = "user-list.css"
)
public class UserList
{
    private final UserDirectory directory;

    public final FormControl<String> name = new FormControl<>("", Validators.required());
    public final FormGroup form = new FormGroup(name);
    public final Signal<String> newUser = name.value;
    public final Computed<Boolean> canAdd = form.valid;
    public final Computed<List<User>> users;
    public final Computed<Integer> userCount;

    public UserList(UserDirectory directory)
    {
        this.directory = directory;
        users = directory.users();
        userCount = directory.userCount();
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
            form.reset();
        }
    }

    public void removeUser(User user)
    {
        directory.removeUser(user);
    }

    public void clearUsers()
    {
        directory.clearUsers();
    }
}
