/*
 * Axiora | RouterTest.java
 * Verifies guarded navigation, page disposal, history, and parameter injection.
 */

package io.axiora.core;

import io.axiora.reactive.Signal;
import io.axiora.router.ActivatedRoute;
import io.axiora.router.CanDeactivate;
import io.axiora.router.Route;
import io.axiora.router.RouteGuard;
import io.axiora.router.Router;
import io.axiora.router.Routes;
import io.axiora.template.DomBinder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.axiora.reactive.Signals.signal;
import static org.junit.jupiter.api.Assertions.*;

public class RouterTest
{
    @Routes(
    {
        @Route(path = "/", component = Page.class),
        @Route(path = "/items/:id", component = Page.class, guard = Permission.class),
        @Route(path = "/broken", component = Broken.class),
        @Route(path = "**", component = Page.class)
    })
    public static class Table
    {
    }

    @Component(selector = "test-shell", templateUrl = "router-shell.html", routes = Table.class)
    public static class Shell
    {
        public final Signal<Integer> id = signal(7);
        public final Signal<String> destination = signal("/items/8");
        final Router router;

        public Shell(Router router)
        {
            this.router = router;
        }
    }

    @Injectable
    public static class Permission implements RouteGuard
    {
        boolean enter = true;
        boolean leave = true;
        int created;
        int destroyed;
        int closed;

        @Override
        public boolean canActivate(ActivatedRoute destination)
        {
            return enter && destination.param("id") != null;
        }
    }

    @Injectable
    public static class Local implements AutoCloseable
    {
        final Permission permission;

        public Local(Permission permission)
        {
            this.permission = permission;
        }

        @Override
        public void close()
        {
            permission.closed++;
        }
    }

    @Component(selector = "test-page", templateUrl = "router-page.html", providers = @Provider(provide = Local.class))
    public static class Page implements CanDeactivate, OnDestroy
    {
        public final String label;
        public final Signal<Integer> count = signal(0);
        private final Permission permission;

        public Page(ActivatedRoute route, Local local)
        {
            label = route.param("id") == null ? route.route().path() : route.param("id");
            permission = local.permission;
            permission.created++;
        }

        public void increment()
        {
            count.update(value -> value + 1);
        }

        @Override
        public boolean canDeactivate(ActivatedRoute next)
        {
            return permission.leave;
        }

        @Override
        public void onDestroy()
        {
            permission.destroyed++;
        }
    }

    @Component(selector = "test-broken", templateUrl = "router-page.html", providers = @Provider(provide = Local.class))
    public static class Broken implements OnInit
    {
        public Broken(Local local)
        {
        }

        @Override
        public void onInit()
        {
            throw new IllegalStateException("Page initialization failed");
        }
    }

    private final List<ErrorHandler.Failure> failures = new ArrayList<>();
    private final Injector injector = Injector.forRoot(Shell.class, Map.of(ErrorHandler.class, (ErrorHandler) failures::add));
    private final Shell shell = injector.construct(Shell.class);
    private final Router router = shell.router;
    private final Permission permission = injector.get(Permission.class);
    private Document doc;
    private DomBinder binder;

    @BeforeEach
    void mount() throws Exception
    {
        String html = ComponentLoader.load(Shell.class).html();
        doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
                new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
        binder = new DomBinder(doc, doc.getDocumentElement(), shell, injector);
        assertEquals("/", router.path.get());
        assertEquals(1, permission.created);
    }

    @AfterEach
    void close()
    {
        if (binder != null)
        {
            binder.close();
        }
        injector.close();
        assertEquals(permission.created, permission.destroyed);
    }

    private Element element(String tag, int index)
    {
        return (Element) doc.getElementsByTagName(tag).item(index);
    }

    private void click(Element element)
    {
        var event = ((DocumentEvent) doc).createEvent("Event");
        event.initEvent("click", true, true);
        ((EventTarget) element).dispatchEvent(event);
    }

    @Test
    void cancellationPreservesNodeLocalStateAndHistory()
    {
        var original = element("button", 0);
        click(original);
        permission.enter = false;
        click(element("a", 1));
        assertSame(original, element("button", 0));
        assertEquals("/:1", original.getTextContent());
        assertEquals(1, permission.created);
        assertEquals(0, permission.closed);
        assertFalse(router.canGoBack.get());
        permission.enter = true;
        assertTrue(router.navigate("/items/42"));
        permission.leave = false;
        var item = element("button", 0);
        assertFalse(router.back());
        assertSame(item, element("button", 0));
        assertEquals("/items/42", router.path.get());
        assertFalse(router.canGoForward.get());
        assertTrue(failures.isEmpty());
    }

    @Test
    void successfulLinksReplaceOnlyThePageAndReleaseTheOldScope()
    {
        var link = element("a", 1);
        var original = element("button", 0);
        shell.id.set(12);
        click(link);
        assertSame(link, element("a", 1));
        assertEquals("page", link.getAttribute("aria-current"));
        assertEquals("12:0", element("button", 0).getTextContent());
        assertEquals(1, permission.destroyed);
        assertEquals(1, permission.closed);
        click(original);
        assertEquals("/:0", original.getTextContent());
        shell.destination.set("/items/a%20b+c");
        click(element("a", 2));
        assertEquals("a b+c", router.current.get().param("id"));
        assertEquals("a b+c:0", element("button", 0).getTextContent());
        assertTrue(router.navigate("/items/a%20b+c"));
        assertEquals(3, permission.created);
        binder.close();
        assertEquals(3, permission.closed);
        assertFalse(router.back());
        assertTrue(failures.isEmpty());
    }

    @Test
    void guardsAlsoApplyToHistoryAndNewLinksDiscardForwardEntries()
    {
        assertFalse(router.back());
        assertTrue(router.navigate("/items/1"));
        assertTrue(router.navigate("/unknown/path"));
        assertEquals("**:0", element("button", 0).getTextContent());
        assertEquals("/unknown/path", router.path.get());
        permission.enter = false;
        assertFalse(router.back());
        permission.enter = true;
        assertTrue(router.back());
        assertTrue(router.back());
        assertTrue(router.forward());
        assertEquals("/items/1", router.path.get());
        assertTrue(router.canGoForward.get());
        assertTrue(router.navigate("/items/2"));
        assertFalse(router.forward());
        assertTrue(failures.isEmpty());
    }

    @Test
    void failedMountReleasesOnlyTheCandidate()
    {
        var original = element("button", 0);
        assertFalse(router.navigate("/broken"));
        assertSame(original, element("button", 0));
        assertEquals(1, permission.closed);
        assertEquals(0, permission.destroyed);
        assertEquals(1, failures.size());
        assertEquals(Broken.class, failures.getFirst().component());
        assertEquals("onInit", failures.getFirst().operation());
        assertFalse(router.canGoBack.get());
        assertTrue(router.navigate("/items/4"));
    }
}
