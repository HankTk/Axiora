/*
 * Axiora | UserDetail.java
 * Loads the selected user and cancels outstanding work when the page closes.
 */

package example.axiora.app.features.users.detail;

import example.axiora.app.features.users.User;
import example.axiora.app.features.users.UserDirectory;
import io.axiora.async.AsyncTask;
import io.axiora.async.UiExecutor;
import io.axiora.core.Component;
import io.axiora.core.DestroyRef;
import io.axiora.core.OnInit;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.router.ActivatedRoute;
import io.axiora.ui.AxAlert.AxAlert;
import io.axiora.ui.AxBreadcrumb.AxBreadcrumb;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxCard.AxCard;
import io.axiora.ui.AxPlaceholder.AxPlaceholder;
import io.axiora.ui.AxSpinner.AxSpinner;
import java.util.List;
import java.util.NoSuchElementException;

@Component(
    imports =
    {
        AxAlert.class,
        AxBreadcrumb.class,
        AxButton.class,
        AxCard.class,
        AxPlaceholder.class,
        AxSpinner.class
    },
    selector = "app-user-detail",
    templateUrl = "user-detail.html"
)
public class UserDetail implements OnInit
{
    private final String id;
    private final UserDirectory directory;
    public final AsyncTask<User> lookup;
    public final Computed<String> errorKey;
    public final Computed<String> reloadKey;
    public final Computed<List<AxBreadcrumb.Item>> ancestors;

    public UserDetail(ActivatedRoute route, UserDirectory directory, UiExecutor ui, DestroyRef lifetime, I18n messages)
    {
        this.id = route.param("id");
        this.directory = directory;
        ancestors = new Computed<>(() -> List.of(
                new AxBreadcrumb.Item(messages.translate("nav.home"), "/"),
                new AxBreadcrumb.Item(messages.translate("users.title"), "/users")));
        lookup = new AsyncTask<>(ui, lifetime);
        reloadKey = new Computed<>(() -> lookup.succeeded.get() ? "users.reload" : "users.retry");
        errorKey = new Computed<>(() -> lookup.error.get() instanceof NoSuchElementException
                ? "users.missing" : "users.loadError");
    }

    @Override
    public void onInit()
    {
        reload();
    }

    public void reload()
    {
        lookup.start(() -> directory.findByIdAsync(id));
    }

    public void cancel()
    {
        lookup.cancel();
    }
}
