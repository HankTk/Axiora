/*
 * Axiora | App.java
 * Hosts navigation and the shared user directory.
 */

package example.axiora.app;

import example.axiora.app.features.users.UserDirectory;
import example.axiora.app.features.users.UserService;
import example.axiora.app.layout.header.Header;
import io.axiora.core.Component;
import io.axiora.core.Provider;
import io.axiora.router.Router;
import io.axiora.ui.button.Button;

@Component(
    selector = "app-root",
    routes = AppRoutes.class,
    templateUrl = "app.html",
    globalStyleUrls =
    {
        "/vendor/bootstrap/bootstrap.min.css",
        "/vendor/bootstrap-icons/bootstrap-icons.min.css",
        "/styles.css"
    },
    styleUrl = "app.css",
    globalScriptUrls =
    {
        "/vendor/bootstrap/bootstrap.bundle.min.js",
        "/bootstrap-init.js",
        "/io/axiora/ui/dialog/dialog.js"
    },
    providers =
    {
        @Provider(provide = UserDirectory.class, useExisting = UserService.class)
    },
    imports = { Header.class, Button.class }
)
public class App
{
    public final Router router;

    public App(Router router)
    {
        this.router = router;
    }

    public void back()
    {
        router.back();
    }

    public void forward()
    {
        router.forward();
    }
}
