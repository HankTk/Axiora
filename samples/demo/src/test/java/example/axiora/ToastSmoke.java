package example.axiora;

import io.axiora.core.Component;
import io.axiora.core.ComponentFixture;
import io.axiora.reactive.Signal;
import io.axiora.ui.AxToast.AxToast;
import static io.axiora.reactive.Signals.signal;

@Component(
    selector = "test-toast",
    templateUrl = "toast-smoke.html",
    imports = AxToast.class,
    globalScriptUrls = "/io/axiora/ui/AxToast/ax-toast.js"
)
public class ToastSmoke
{
    public final Signal<Boolean> mounted = signal(true);
    public final Signal<Boolean> visible = signal(true);
    public final Signal<Integer> delay = signal(0);
    public final Signal<Integer> revision = signal(0);

    static void verify()
    {
        try (var page = ComponentFixture.mount(ToastSmoke.class))
        {
            page.assertText(".toast-body", "Saved");
            page.evaluate("document.querySelector('.toast button').focus()");
            if (!Boolean.TRUE.equals(page.evaluate("document.activeElement.matches('.toast button')")))
            {
                throw new AssertionError("Toast close button did not receive focus");
            }
            page.update(component -> component.delay.set(200));
            waitPastDelay(page);
            page.assertText("output", "true");
            page.evaluate("document.querySelector('button').focus()");
            page.await("focus exit restarts timer", () -> page.text("output").equals("false"));

            page.update(component -> component.visible.set(true));
            page.assertText(".toast-body", "Saved");
            page.update(component ->
            {
                component.revision.set(1);
                component.mounted.set(false);
            });
            waitPastDelay(page);
            page.assertText("output", "true");
        }
    }

    private static void waitPastDelay(ComponentFixture<ToastSmoke> page)
    {
        page.evaluate("window.elapsed = false; setTimeout(() => window.elapsed = true, 350)");
        page.await("toast delay elapsed", () -> Boolean.TRUE.equals(page.evaluate("window.elapsed")));
    }
}
