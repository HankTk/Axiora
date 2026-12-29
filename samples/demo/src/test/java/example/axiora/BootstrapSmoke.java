package example.axiora;

import io.axiora.core.Component;
import io.axiora.core.ComponentFixture;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxModal.AxModal;
import io.axiora.ui.AxNav.AxNav;
import io.axiora.ui.AxTabs.AxTabs;
import java.util.List;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "test-bootstrap",
    templateUrl = "bootstrap-smoke.html",
    imports =
    {
        AxButton.class,
        AxModal.class,
        AxNav.class,
        AxTabs.class
    },
    globalStyleUrl = "/vendor/bootstrap/bootstrap.min.css",
    globalScriptUrls =
    {
        "/vendor/bootstrap/bootstrap.bundle.min.js",
        "/io/axiora/ui/AxButton/ax-button.js",
        "/io/axiora/ui/AxModal/ax-modal.js",
        "/io/axiora/ui/AxTabs/ax-tabs.js"
    }
)
public class BootstrapSmoke
{
    public final Signal<Boolean> pressed = signal(false);
    public final Signal<Boolean> mounted = signal(true);
    public final Signal<Boolean> open = signal(false);
    public final Signal<Integer> selected = signal(0);
    public final List<String> labels = List.of("One", "Two", "Three");
    public final List<Integer> disabled = List.of(1);

    static void verify()
    {
        try (var page = ComponentFixture.mount(BootstrapSmoke.class))
        {
            page.click("ax-button .btn-outline-danger.btn-lg");
            page.assertText("#pressed", "true");
            page.evaluate("bootstrap.Button.getOrCreateInstance(document.querySelector('ax-button button')).toggle()");
            page.await("Button.toggle", () -> page.text("#pressed").equals("false"));
            page.assertAttribute("ax-button a.disabled", "tabindex", "-1");
            page.assertText(".nav-underline .nav-link", "Link");
            page.evaluate("document.querySelector('[role=tab]').dispatchEvent(new KeyboardEvent('keydown', {key:'ArrowDown', bubbles:true, cancelable:true}))");
            page.assertText("#selected", "2");
            page.assertText(".tab-pane.active", "Third");
            page.update(c -> c.selected.set(0));
            page.await("Java tab selection", () -> page.text(".tab-pane.active").equals("First"));
            page.evaluate("document.querySelector('[role=tab]:last-child').addEventListener('show.bs.tab', e => e.preventDefault(), {once:true})");
            page.click("[role=tab]:last-child");
            page.assertText("#selected", "0");
            page.update(c -> c.open.set(true));
            page.await("Java modal open", () -> Boolean.TRUE.equals(page.evaluate("!!document.querySelector('.modal.show')")));
            page.assertAttribute(".modal.show", "role", "dialog");
            page.click(".modal-lg.modal-fullscreen-md-down.modal-dialog-centered.modal-dialog-scrollable .modal-content button");
            page.assertText("#open", "false");
            page.evaluate("bootstrap.Modal.getOrCreateInstance(document.querySelector('.modal')).show()");
            page.assertText("#open", "true");
            page.update(c -> c.mounted.set(false));
            page.await("Modal cleanup", () -> Boolean.TRUE.equals(page.evaluate("!document.querySelector('.modal-backdrop,body.modal-open')")));
        }
    }
}
