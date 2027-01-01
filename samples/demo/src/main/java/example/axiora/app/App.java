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
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import io.axiora.reactive.Signals;
import io.axiora.router.Router;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxNavbar.AxNavbar;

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
        "/component-tree.js",
        "/io/axiora/ui/AxButton/ax-button.js",
        "/io/axiora/ui/AxModal/ax-modal.js",
        "/io/axiora/ui/AxTabs/ax-tabs.js",
        "/io/axiora/ui/AxDialog/ax-dialog.js",
        "/io/axiora/ui/AxAccordion/ax-accordion.js",
        "/io/axiora/ui/AxCollapse/ax-collapse.js",
        "/io/axiora/ui/AxDropdown/ax-dropdown.js",
        "/io/axiora/ui/AxTooltip/ax-tooltip.js",
        "/io/axiora/ui/AxPopover/ax-popover.js",
        "/io/axiora/ui/AxToast/ax-toast.js",
        "/io/axiora/ui/AxOffcanvas/ax-offcanvas.js",
        "/io/axiora/ui/AxCarousel/ax-carousel.js",
        "/io/axiora/ui/AxScrollspy/ax-scrollspy.js"
    },
    providers =
    {
        @Provider(provide = UserDirectory.class, useExisting = UserService.class)
    },
    imports =
    {
        Header.class,
        AxButton.class,
        AxNavbar.class
    }
)
public class App
{
    public final Router router;

    public final Computed<Boolean> inControls;

    public final Signal<Boolean> sidebarOpen = Signals.signal(true);

    public final Computed<String> sidebarAction = new Computed<>(() ->
        sidebarOpen.get() ? "nav.closeSidebar" : "nav.openSidebar");

    public void toggleSidebar()
    {
        sidebarOpen.set(!sidebarOpen.get());
    }

    public App(Router router)
    {
        this.router = router;
        inControls = new Computed<>(() -> router.path.get().equals("/ui") || router.path.get().startsWith("/ui/"));
    }
}
