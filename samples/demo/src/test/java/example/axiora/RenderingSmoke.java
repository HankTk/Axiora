/*
 * Axiora | RenderingSmoke.java
 * Verifies the packaged demo with a local provider override and real WebKit rendering.
 */

package example.axiora;

import example.axiora.app.App;
import example.axiora.app.features.users.UserDirectory;
import example.axiora.app.features.users.UserService;
import io.axiora.core.ComponentFixture;
import javafx.application.Platform;
import java.util.Map;

public final class RenderingSmoke
{
    public static void main(String[] args)
    {
        Platform.startup(() -> Platform.setImplicitExit(false));
        try
        {
            verify();
            ContainerSmoke.verify();
            ToastSmoke.verify();
            BootstrapSmoke.verify();
            System.out.println("PASS: provider overrides, DOM events, locale, local assets, Bootstrap and UI controls");
        }
        finally
        {
            Platform.exit();
        }
    }

    private static void verify()
    {
        var users = new UserService();
        users.clearUsers();
        users.addUser("Fixture");
        try (var page = ComponentFixture.mount(App.class, Map.of(UserDirectory.class, users)))
        {
            page.click(".sidebar-toggle");
            page.assertAttribute(".sidebar-toggle", "aria-expanded", "false");
            page.assertAttribute(".sidebar-toggle .bi-chevron-right", "aria-hidden", "true");
            page.await("sidebar closed", () -> Boolean.TRUE.equals(page.evaluate(
                "document.querySelector('.sidebar').offsetWidth === 0")));
            page.click(".sidebar-toggle");
            page.assertAttribute(".sidebar-toggle", "aria-expanded", "true");
            page.assertAttribute(".sidebar-toggle .bi-chevron-left", "aria-hidden", "true");
            page.await("sidebar open", () -> Boolean.TRUE.equals(page.evaluate(
                "document.querySelector('.sidebar').offsetWidth > 0")));
            page.click("ax-button[lang=en] button");
            page.assertText("h1", "Component playground");
            page.assertText("ax-card.users .card ax-list-group .list-group-flush li .name", "Fixture");
            page.assertAttribute("ax-button-group .btn-group", "role", "group");
            if (!Boolean.TRUE.equals(page.evaluate("""
                    getComputedStyle(document.querySelector('ax-card.users .card')).paddingLeft === '28px'
                    """)))
            {
                throw new AssertionError("Card spacing is incorrect");
            }
            page.assertText("ax-badge .badge.rounded-pill.text-bg-success", "1");
            page.assertAttribute("ax-progress .progress", "aria-valuenow", "0");
            page.assertAttribute("ax-button[lang=en] button", "aria-pressed", "true");
            page.input("#new-user", "  ");
            page.dispatch("#new-user", "blur");
            page.assertAttribute("ax-text-field #new-user", "aria-invalid", "true");
            if (!Boolean.TRUE.equals(page.evaluate("document.querySelector('.users button[type=submit]').disabled")))
            {
                throw new AssertionError("Blank names must disable the submit button");
            }
            page.input("#new-user", "Morgan");
            page.assertAttribute("#new-user", "aria-invalid", "false");
            page.click(".users ax-button button[type=submit]");
            page.assertText(".users .number", "2");
            page.assertText(".users li:last-child .name", "Morgan");
            page.click(".actions .primary");
            page.assertAttribute("ax-progress .progress", "aria-valuenow", "1");
            page.assertAttribute("ax-progress .progress", "aria-valuemax", "10");
            page.assertText("ax-badge .badge", "2");
            page.assertText(".display strong", "1");
            page.await("Bootstrap CSS and the local icon font", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.fonts.check('16px bootstrap-icons') &&
                    Array.from(document.fonts).some(font => font.family.includes('bootstrap-icons') && font.status === 'loaded') &&
                    getComputedStyle(document.querySelector('.workspace')).display === 'flex' &&
                    getComputedStyle(document.querySelector('.bi-activity'), '::before').content !== 'none' &&
                    document.querySelector('.bi-activity').getBoundingClientRect().width > 0
                    """)));
            page.await("bundled icon URL", () -> Boolean.TRUE.equals(page.evaluate("""
                    Array.from(document.styleSheets[0].cssRules).some(rule =>
                        rule.cssText.includes('bootstrap-icons.woff') &&
                        /(?:jar:)?file:/.test(rule.cssText))
                    """)));
            page.input("#new-user", "Draft");
            page.click("ax-button[lang=ja] button");
            page.assertText("h1", "コンポーネントのデモ");
            page.assertText(".display strong", "1");
            page.assertAttribute("html", "lang", "ja");
            page.assertAttribute("#new-user", "placeholder", "名前を入力");
            page.assertText(".preview", "プレビュー：Draft");
            page.evaluate("""
                    const modal = document.querySelector('#app-settings');
                    modal.addEventListener('shown.bs.modal', () => modal.dataset.ready = 'yes', {once: true});
                    modal.addEventListener('hidden.bs.modal', () => modal.dataset.ready = 'no', {once: true});
                    """);
            page.click(".app-settings button");
            page.await("visible Bootstrap modal", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('#app-settings.show')?.dataset.ready === 'yes' &&
                    getComputedStyle(document.querySelector('#app-settings')).opacity === '1'
                    """)));
            page.assertText("#settings-title", "設定");
            page.assertText("#app-settings .modal-body > h3", "Axiora について");
            page.await("visible language switcher in settings", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('#app-settings .languages fieldset').offsetWidth > 0 &&
                    !document.querySelector('header .languages')
                    """)));
            page.click("#app-settings ax-button[lang=en] button");
            page.assertText("#app-settings.show #settings-title", "Settings");
            page.click("#app-settings ax-button[lang=ja] button");
            page.assertText("#app-settings.show #settings-title", "設定");
            page.assertText("#app-settings .subtitle", "Java UI サンプル");
            page.assertText("#app-settings .version", "v1.0.0");
            page.click(".modal-header ax-close-button button");
            page.await("modal backdrop removal", () -> Boolean.TRUE.equals(page.evaluate("""
                    !document.querySelector('.modal-backdrop') &&
                    document.querySelector('#app-settings').dataset.ready === 'no'
                    """)));
            page.dispatch(".actions .increment", "mouseover");
            page.await("translated AxTooltip", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('.tooltip.show .tooltip-inner')?.textContent === '1増やす'
                    """)));
            page.dispatch(".actions .increment", "mouseout");
            page.await("tooltip removal", () -> Boolean.TRUE.equals(page.evaluate("!document.querySelector('.tooltip.show')")));
            page.click("ax-button[lang=en] button");
            page.assertText("h1", "Component playground");
            page.evaluate("document.querySelector('.increment button').focus()");
            page.await("tooltip describes the focused button", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.getElementById(document.activeElement.getAttribute('aria-describedby'))
                        ?.matches('.tooltip.show[role=tooltip]') === true
                    """)));
            page.assertText(".tooltip.show .tooltip-inner", "Increment");
            page.evaluate("document.dispatchEvent(new KeyboardEvent('keydown', {key:'Escape'}))");
            page.await("Escape dismisses tooltip", () -> Boolean.TRUE.equals(page.evaluate(
                    "!document.querySelector('.tooltip.show')")));
            page.update(app -> app.router.navigate("/users"));
            page.assertText(".users .number", "2");
            page.click(".sidebar a[href='/ui']");
            page.await("list inside Controls beside the preview", () -> Boolean.TRUE.equals(page.evaluate("""
                    !document.querySelector('.sidebar #component-tree') &&
                    document.querySelector('.catalog #component-tree').offsetWidth > 0 &&
                    document.querySelector('.catalog #component-tree').getBoundingClientRect().right <=
                        document.querySelector('.catalog .preview').getBoundingClientRect().left
                    """)));

            page.assertText("#component-tree [aria-current=page]", "AxButton");

            page.click("#component-tree a[href='/ui/alert']");
            page.assertText(".catalog h2", "AxAlert");
            page.update(app -> app.router.back());
            page.assertText("#component-tree [aria-current=page]", "AxButton");
            verifyCatalog(page);
            page.click("#component-tree a[href='/ui/examples']");
            page.assertText("#component-tree [aria-current=page]", "Combined examples");
            page.assertAttribute("ax-alert .alert-info", "role", "alert");
            page.assertAttribute("ax-alert ax-close-button button", "aria-label", "Close");
            page.click("ax-alert ax-close-button button");
            if (!Boolean.TRUE.equals(page.evaluate("!document.querySelector('ax-alert .alert')")))
            {
                throw new AssertionError("Dismissed alert is still visible");
            }
            page.assertText("ax-table p", "No tasks to display.");
            page.click("ax-popover button");
            page.assertAttribute("ax-popover button", "aria-expanded", "true");
            page.assertText("ax-popover .popover-header", "Task");
            if (!Boolean.TRUE.equals(page.evaluate("""
                    document.getElementById(document.querySelector('ax-popover button').getAttribute('aria-describedby'))
                        ?.getBoundingClientRect().width > 0
                    """)))
            {
                throw new AssertionError("Popover does not describe its trigger");
            }
            page.evaluate("document.dispatchEvent(new KeyboardEvent('keydown', {key:'Escape'}))");
            checkFocus(page, "ax-popover button");
            page.assertAttribute("ax-popover button", "aria-expanded", "false");
            page.click("ax-popover button");
            page.click("app-controls h1");
            page.assertAttribute("ax-popover button", "aria-expanded", "false");
            page.input("ax-text-field input", "  ");
            page.click(".entry ax-button button");
            page.assertText("ax-table p", "No tasks to display.");
            page.input("ax-text-field input", "Review");
            page.click(".entry ax-button button");
            page.assertText("ax-table td", "Review");
            page.assertText("ax-toast .toast-body", "Task added: Review");
            page.click("ax-toast .btn-close");
            page.await("toast dismissed", () -> Boolean.TRUE.equals(page.evaluate("!document.querySelector('.toast')")));
            page.assertText("ax-table td:last-child", "P2");
            if (!Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('ax-text-field input').value === '' &&
                    document.querySelector('.entry ax-button button').disabled
                    """)))
            {
                throw new AssertionError("The entry field and button did not reset after adding a task");
            }
            page.click("ax-checkbox input");
            if (!Boolean.TRUE.equals(page.evaluate(
                    "getComputedStyle(document.querySelector('ax-checkbox input:checked')).backgroundImage !== 'none'")))
            {
                throw new AssertionError("Missing ax-checkbox selection indicator");
            }
            page.assertText("ax-table p", "No tasks to display.");
            page.evaluate("document.querySelector('ax-select select').value = 'P1'");
            page.dispatch("ax-select select", "change");
            page.input("ax-text-field input", "Ship");
            page.click(".entry ax-button button");
            page.assertText("ax-table td", "Ship");
            page.click("ax-button[lang=ja] button");
            page.assertText("ax-toast .toast-body", "タスクを追加しました：Ship");
            page.assertText("ax-table th", "タスク名");
            page.assertText(".entry ax-button button", "追加");
            page.click("ax-checkbox input");
            page.assertText("ax-table tbody tr:first-child td", "Review");
            page.assertText("ax-table tbody tr:last-child td", "Ship");
            verifyControls(page);
            page.click("ax-popover button");
            page.click(".entry ax-button button");
            page.assertText("ax-toast .toast-body", "Task added: Plan");
            page.update(app -> app.router.navigate("/users"));
            page.await("route clears overlays", () -> Boolean.TRUE.equals(page.evaluate(
                    "!document.querySelector('ax-toast, ax-popover, .tooltip.show')")));
        }
        try (var fresh = ComponentFixture.mount(App.class))
        {
            fresh.assertText(".users .number", "3");
            verifyNavigation(fresh);
            verifyTour(fresh);
        }
    }

    private static void verifyPie(ComponentFixture<App> page, int... values)
    {
        page.evaluate("document.querySelector('ax-chart .pie').scrollIntoView({block:'center'})");
        double total = java.util.Arrays.stream(values).sum();
        page.await("rendered pie sectors match city totals", () ->
        {
            String pie = "document.querySelector('ax-chart .pie').getBoundingClientRect()";
            double radius = ((Number) page.evaluate(pie + ".width")).doubleValue() / 2;
            double x = ((Number) page.evaluate(pie + ".left")).doubleValue() + radius;
            double y = ((Number) page.evaluate(pie + ".top")).doubleValue() + radius;
            var image = page.snapshot();
            if (radius <= 0 || x < radius || y < radius || x + radius > image.getWidth() || y + radius > image.getHeight())
            {
                return false;
            }
            int[] colors = { 0x007765, 0x4778b4, 0xd58a32 };
            int[] counts = new int[colors.length];
            for (int degree = 0; degree < 360; degree++)
            {
                double angle = Math.toRadians(degree);
                int px = (int) (x + radius * .8 * Math.sin(angle));
                int py = (int) (y - radius * .8 * Math.cos(angle));
                int rgb = image.getPixelReader().getArgb(px, py) & 0xffffff;
                for (int i = 0; i < colors.length; i++)
                {
                    if (rgb == colors[i])
                    {
                        counts[i]++;
                    }
                }
            }
            for (int i = 0; i < values.length; i++)
            {
                // Allow a few antialiased pixels at each boundary.
                if (Math.abs(counts[i] - 360 * values[i] / total) > 5)
                {
                    return false;
                }
            }
            return true;
        });
    }

    private static void verifyCatalog(ComponentFixture<App> page)
    {
        page.await("edge-to-edge controls layout", () -> Boolean.TRUE.equals(page.evaluate("""
                (() => {
                    const box = selector => document.querySelector(selector).getBoundingClientRect();
                    const list = document.querySelector('#component-tree');
                    return Math.abs(innerHeight - box('.component-nav').bottom - 16) <= 1 &&
                        list.offsetWidth - list.clientWidth <= 10 &&
                        box('#component-tree').left + list.clientWidth -
                            box('#component-tree [aria-current=page]').right >= 8 &&
                        !document.querySelector('footer') && box('.sidebar').left === 0 &&
                        box('.sidebar').right === box('main').left &&
                        box('main').top === box('header').bottom &&
                        box('main').right === document.documentElement.clientWidth;
                })()
                """)));
        page.assertText(".catalog h2", "AxButton");
        page.click(".sidebar-toggle");
        page.await("closed sidebar spacing", () -> Boolean.TRUE.equals(page.evaluate("""
                document.querySelector('.component-nav').getBoundingClientRect().left === 16 &&
                document.querySelector('.catalog h1').getBoundingClientRect().left >=
                    document.querySelector('.sidebar-toggle').getBoundingClientRect().right + 8
                """)));
        page.click(".sidebar-toggle");
        page.setWindowWidth(900);
        page.await("compact component navigation", () -> Boolean.TRUE.equals(page.evaluate("""
                document.querySelector('#component-tree').scrollHeight >
                    document.querySelector('#component-tree').clientHeight &&
                document.querySelector('.component-nav').getBoundingClientRect().bottom <=
                    document.querySelector('.preview').getBoundingClientRect().top
                """)));
        page.assertText(".states button:disabled", "Disabled");
        page.assertText(".states button.active:not([aria-pressed])", "Active");
        for (String color : new String[]
        {
            "primary", "secondary", "success", "danger", "warning", "info", "light", "dark"
        })
        {
            page.assertText(".variants .btn-" + color, color);
            page.assertText(".outlines .btn-outline-" + color, color);
        }
        page.assertText(".variants .btn-link", "link");
        page.click(".states button[aria-pressed]");
        page.assertText(".states output", "aria-pressed = false");
        page.click(".states button[aria-pressed]");
        page.assertText(".states output", "aria-pressed = true");
        page.click("ax-button[lang=ja] button");
        page.assertText(".states button:disabled", "無効");
        page.click("ax-button[lang=en] button");
        String options = page.evaluate("Array.from(document.querySelectorAll('#component-tree li:not(:last-child) a'), o => o.textContent.trim()).join(',')").toString();
        if (options.split(",").length != 35)
        {
            throw new AssertionError("Incomplete component catalog: " + options);
        }
        int index = 0;
        for (String name : options.split(","))
        {
            page.click("#component-tree li:nth-child(" + (++index) + ") a");
            page.assertText(".catalog h2", name);
            page.assertText("#component-tree [aria-current=page]", name);
            if (name.equals("AxChart"))
            {
                page.assertText("ax-chart .legend li:first-child", "Tokyo");
                page.assertText("ax-chart .groups li:last-child .entry:first-child .value", "156");
                page.await("six horizontal groups of three bars", () -> Boolean.TRUE.equals(page.evaluate("""
                        document.querySelectorAll('ax-chart .groups .bar').length === 18 &&
                        document.querySelector('ax-chart .groups .bar').offsetWidth > 0
                        """)));
                page.click(".group-toggle input");
                page.assertText("ax-chart li:nth-child(2) strong", "-12");
                page.assertAttribute("ax-chart .track", "aria-hidden", "true");
                page.click(".sample ax-checkbox input");
                page.assertText("ax-chart li:nth-child(2) strong", "12");
                page.await("chart updates the negative bar", () -> Boolean.TRUE.equals(page.evaluate("""
                        document.querySelector('ax-chart li:last-child .negative').offsetWidth > 0 &&
                        !document.querySelector('ax-chart li:nth-child(2) .negative')
                        """)));
                page.click(".chart-types button:nth-child(2)");
                page.await("vertical bar", () -> Boolean.TRUE.equals(page.evaluate(
                        "document.querySelector('ax-chart .vertical .negative').offsetHeight > 0")));
                page.click(".group-toggle input");
                page.assertText("ax-chart .vertical li:last-child .entry:first-child .value", "120");
                page.await("vertical series share a scale", () -> Boolean.TRUE.equals(page.evaluate("""
                        (() => {
                            const bars = document.querySelectorAll('ax-chart .vertical .bar');
                            return bars.length === 18 && bars[0].offsetHeight > 0 &&
                                Math.abs(bars[15].offsetHeight - 2 * bars[0].offsetHeight) <= 1;
                        })()
                        """)));
                page.click(".chart-types button:nth-child(3)");
                page.await("three monthly series", () -> Boolean.TRUE.equals(page.evaluate("""
                        document.querySelectorAll('ax-chart .dot').length === 18 &&
                        document.querySelectorAll('ax-chart polyline').length === 3 &&
                        Array.from(document.querySelectorAll('ax-chart polyline')).every(p => p.getTotalLength() > 0)
                        """)));
                page.assertText("ax-chart tbody tr:first-child th", "Tokyo");
                page.assertText("ax-chart tbody tr:first-child td:last-child", "120");
                page.click(".sample ax-checkbox input");
                page.assertText("ax-chart tbody tr:first-child td:last-child", "156");
                page.click(".sample ax-checkbox input");
                page.click(".chart-types button:nth-child(4)");
                page.assertText("ax-chart li:first-child strong", "120");
                verifyPie(page, 120, 96, 84);
                page.click(".sample ax-checkbox input");
                page.assertText("ax-chart li:first-child strong", "156");
                verifyPie(page, 156, 84, 108);
                page.click(".chart-types button:first-child");
                page.assertText("ax-chart .groups li:last-child .entry:first-child .value", "156");
            }
            String tag = name.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase(java.util.Locale.ROOT);
            if (!Boolean.TRUE.equals(page.evaluate("!!document.querySelector('.sample " + tag + "')")))
            {
                throw new AssertionError("Missing sample for " + name);
            }
        }
        page.setWindowWidth(1200);
        page.await("active component tree link is in view", () -> Boolean.TRUE.equals(page.evaluate("""
                (() => {
                    const tree = document.querySelector('#component-tree');
                    const item = tree.querySelector('[aria-current=page]').getBoundingClientRect();
                    const bounds = tree.getBoundingClientRect();
                    return tree.scrollTop > 0 && item.top >= bounds.top - 1 && item.bottom <= bounds.bottom + 1;
                })()
                """)));
    }

    private static void verifyTour(ComponentFixture<App> page)
    {
        page.update(app -> app.router.navigate("/ui/examples"));
        page.click("ax-button[lang=ja] button");
        page.click("ax-tabs [role=tablist] button:last-child");
        page.assertText("ax-tabs [role=tablist] .active", "使い方");
        page.assertText("ax-carousel .active h3", "タスク");
        page.click("ax-carousel .previous");
        page.assertText("ax-carousel .active h3", "ツリーと表");
        page.evaluate("""
                window.tourKey = (key, shiftKey = false) => document.activeElement.dispatchEvent(
                    new KeyboardEvent('keydown', {key, shiftKey, bubbles: true, cancelable: true}));
                document.querySelector('ax-carousel .next').focus();
                tourKey('ArrowRight');
                """);
        page.assertText("ax-carousel .active h3", "タスク");
        page.click("ax-carousel .indicator:nth-child(3)");
        page.assertText("ax-carousel .active h3", "入力と日付");
        page.evaluate("""
                window.oldOverflow = document.body.style.overflow;
                document.querySelector('ax-carousel .next').focus();
                """);
        page.click(".read-more button");
        page.await("focus inside offcanvas", () -> Boolean.TRUE.equals(page.evaluate("""
                document.activeElement.matches('ax-offcanvas .btn-close') &&
                document.body.style.overflow === 'hidden'
                """)));
        page.assertText("ax-scrollspy [aria-current=location]", "入力と日付");
        if (!Boolean.TRUE.equals(page.evaluate("""
                ['.offcanvas.show', '.carousel-item.active'].every(selector =>
                    (getComputedStyle(document.querySelector(selector)).animationName !== 'none') ===
                    window.matchMedia('(prefers-reduced-motion: no-preference)').matches)
                """)))
        {
            throw new AssertionError("Animations do not match the motion preference");
        }
        page.await("scroll to selected chapter", () -> Boolean.TRUE.equals(page.evaluate("""
                Math.abs(document.querySelector('ax-scrollspy .viewport').scrollTop -
                    document.querySelector('ax-scrollspy section:nth-child(2)').offsetTop) < 2
                """)));
        page.evaluate("tourKey('Tab', true)");
        checkFocus(page, "ax-scrollspy .viewport");
        page.evaluate("tourKey('Tab')");
        checkFocus(page, "ax-offcanvas .btn-close");
        page.click("ax-scrollspy .nav-link:last-child");
        page.assertText("ax-carousel .active h3", "ツリーと表");
        page.evaluate("document.querySelector('ax-scrollspy .viewport').scrollTop = 0");
        page.await("scroll updates navigation and slide", () -> Boolean.TRUE.equals(page.evaluate("""
                document.querySelector('ax-scrollspy [aria-current=location]')?.textContent.trim() === 'タスク' &&
                document.querySelector('ax-carousel .active h3').textContent.trim() === 'タスク'
                """)));
        page.evaluate("tourKey('Escape')");
        page.await("drawer returns focus", () -> Boolean.TRUE.equals(page.evaluate("""
                document.activeElement.matches('.read-more button') &&
                document.body.style.overflow === window.oldOverflow
                """)));
        page.click(".read-more button");
        page.click("ax-offcanvas .offcanvas-backdrop");
        page.await("backdrop closes drawer", () -> Boolean.TRUE.equals(page.evaluate(
                "document.querySelector('ax-offcanvas .offcanvas').hidden")));
        page.click("ax-button[lang=en] button");
        page.assertText("ax-tabs [role=tablist] .active", "Quick guide");
        page.click(".read-more button");
        page.await("reopened drawer", () -> Boolean.TRUE.equals(page.evaluate(
                "document.activeElement.matches('ax-offcanvas .btn-close')")));
        page.update(app -> app.router.navigate("/users"));
        page.await("route releases scroll and focus", () -> Boolean.TRUE.equals(page.evaluate("""
                !document.querySelector('ax-offcanvas, ax-carousel, ax-scrollspy') &&
                document.body.style.overflow === window.oldOverflow
                """)));
        page.evaluate("document.querySelector('#new-user').focus()");
        checkFocus(page, "#new-user");
    }

    private static void verifyPlaygroundWidth(ComponentFixture<App> page)
    {
        if (!Boolean.TRUE.equals(page.evaluate("document.documentElement.scrollWidth <= document.documentElement.clientWidth")))
        {
            throw new AssertionError("Playground width " + page.evaluate("document.documentElement.clientWidth") +
                    " overflows to " + page.evaluate("document.documentElement.scrollWidth"));
        }
    }

    private static void verifyNavigation(ComponentFixture<App> page)
    {
        page.click("ax-button[lang=en] button");
        page.assertAttribute("ax-navbar a[href='/']", "aria-current", "page");
        // The window manager can constrain the fixture's initial 1400px scene.
        page.await("desktop playground", () -> Boolean.TRUE.equals(page.evaluate("window.innerWidth > 640")));
        verifyPlaygroundWidth(page);
        page.setWindowWidth(900);
        page.await("tablet playground", () -> Boolean.TRUE.equals(page.evaluate(
                "window.innerWidth > 640 && window.innerWidth < 992")));
        verifyPlaygroundWidth(page);
        page.setWindowWidth(560);
        page.await("mobile playground", () -> Boolean.TRUE.equals(page.evaluate("window.innerWidth <= 640")));
        verifyPlaygroundWidth(page);
        if (!Boolean.TRUE.equals(page.evaluate("""
                getComputedStyle(document.querySelector('main')).backgroundColor ===
                    getComputedStyle(document.body).backgroundColor &&
                getComputedStyle(document.body).backgroundColor !== 'rgb(255, 255, 255)'
                """)))
        {
            throw new AssertionError("Main content must use the application background");
        }
        page.await("collapsed navbar", () -> Boolean.TRUE.equals(page.evaluate("""
                document.querySelector('ax-navbar .navbar-toggler').getAttribute('aria-controls') ===
                    document.querySelector('ax-navbar nav').id &&
                getComputedStyle(document.querySelector('ax-navbar nav')).display === 'none' &&
                getComputedStyle(document.querySelector('ax-navbar .navbar-toggler')).display !== 'none'
                """)));
        page.click("ax-navbar .navbar-toggler");
        page.assertAttribute("ax-navbar .navbar-toggler", "aria-expanded", "true");
        page.await("visible navigation links", () -> Boolean.TRUE.equals(page.evaluate(
                "document.querySelector('ax-navbar a').getBoundingClientRect().width > 0")));
        page.click("ax-navbar a[href='/users']");
        page.assertAttribute("ax-navbar a[href='/users']", "aria-current", "page");
        page.click("ax-navbar .navbar-toggler");
        page.setWindowWidth(1200);
        page.await("desktop navbar", () -> Boolean.TRUE.equals(page.evaluate("""
                getComputedStyle(document.querySelector('ax-navbar nav')).display === 'flex' &&
                getComputedStyle(document.querySelector('ax-navbar .navbar-toggler')).display === 'none'
                """)));
        page.await("sidebar to the left of main content", () -> Boolean.TRUE.equals(page.evaluate("""
                document.querySelector('.sidebar').getBoundingClientRect().right <=
                    document.querySelector('main').getBoundingClientRect().left &&
                document.querySelector('.sidebar a').getBoundingClientRect().bottom <=
                    document.querySelector('.sidebar a[href="/users"]').getBoundingClientRect().top
                """)));
        page.update(app -> app.router.back());
        page.assertAttribute("ax-navbar a[href='/']", "aria-current", "page");
        page.update(app -> app.router.forward());
        page.assertAttribute("ax-navbar a[href='/users']", "aria-current", "page");
        for (String name : new String[]
        {
            "Pat", "Lee", "Robin"
        })
        {
            page.input("#new-user", name);
            page.click(".users button[type=submit]");
        }
        page.assertText("ax-pagination [aria-current=page]", "2");
        page.assertText(".users .name", "Robin");
        page.click("ax-pagination .next");
        page.assertText("ax-pagination [aria-current=page]", "2");
        page.click("ax-pagination .previous");
        page.assertText(".users .name", "Alex");
        page.click("ax-pagination li:nth-child(3) button");
        page.assertText(".users .name", "Robin");
        page.click(".users .delete");
        page.assertText("ax-pagination [aria-current=page]", "1");
        page.assertText(".users .name", "Alex");
        page.click(".users .name");
        page.assertText("ax-breadcrumb [aria-current=page]", "User details");
        page.click("ax-button[lang=ja] button");
        page.assertText("ax-breadcrumb [aria-current=page]", "ユーザー詳細");
        page.assertText("ax-breadcrumb a[href='/users']", "ユーザー一覧");
        page.click("ax-breadcrumb a[href='/']");
        page.assertAttribute("ax-navbar a[href='/']", "aria-current", "page");
        page.assertAttribute("ax-pagination .next", "aria-label", "次のページ");
    }

    private static void verifyControls(ComponentFixture<App> page)
    {
        page.click("ax-tabs [role=tablist] button:nth-child(2)");
        page.click("ax-radio-button input");
        if (!Boolean.TRUE.equals(page.evaluate(
                "getComputedStyle(document.querySelector('ax-radio-button input:checked')).boxShadow !== 'none'")))
        {
            throw new AssertionError("Missing ax-radio-button selection indicator");
        }
        page.click("ax-date-picker .trigger");
        page.click("ax-date-picker .next");
        page.click("ax-date-picker .previous");
        page.click("ax-date-picker .days button:not(:disabled)");
        page.assertText(".examples + output", "P1 · " + java.time.YearMonth.now() + "-01");
        page.click("ax-date-picker .trigger");
        page.click("ax-date-picker .clear");
        page.assertText(".examples + output", "P1 ·");

        page.click("ax-tabs [role=tablist] button:nth-child(3)");
        page.click("ax-tree-view .branch");
        page.click("ax-tree-view li:nth-child(3) .branch");
        page.click("ax-tree-view li:nth-child(4) .node");
        page.assertText("aside output", "Controls.java");
        page.click("ax-tree-view .branch");
        page.assertText("ax-tree-view li:last-child .node", "app");

        String first = "ax-data-grid tbody tr:first-child .cell";
        page.click("ax-data-grid th button");
        page.assertText(first, "Berlin");
        page.click(first);
        page.input("ax-data-grid input", "Zurich");
        page.click("ax-data-grid .cancel");
        page.assertText(first, "Berlin");
        page.click(first);
        page.input("ax-data-grid input", "Zurich");
        page.click("ax-data-grid form .active");
        page.assertText(first, "London");
        page.click("ax-data-grid th button");
        page.assertText(first, "Zurich");
        page.assertText("ax-data-grid tbody tr:first-child td:last-child", "DE");
        page.click(".browser ax-button button");
        page.await("focus in confirmation dialog", () -> Boolean.TRUE.equals(
                page.evaluate("document.activeElement === document.querySelector('ax-dialog .choices button')")));
        page.evaluate("document.dispatchEvent(new KeyboardEvent('keydown', {key: 'Escape'}))");
        page.await("Escape closes the dialog", () -> Boolean.TRUE.equals(
                page.evaluate("!document.querySelector('ax-dialog .choices')")));
        page.assertText(first, "Zurich");
        page.click(".browser ax-button button");
        page.click("ax-dialog .choices .active");
        page.assertText(first, "Tokyo");
        verifySettings(page);
    }

    private static void verifySettings(ComponentFixture<App> page)
    {
        page.click("ax-tabs [role=tablist] button:nth-child(4)");
        page.assertText("ax-tabs [role=tablist] .active", "タスク設定");
        page.evaluate("""
                window.pressKey = key => document.activeElement.dispatchEvent(
                    new KeyboardEvent('keydown', { key, bubbles: true, cancelable: true }));
                document.querySelector('ax-dropdown .dropdown-toggle').focus();
                pressKey('ArrowDown');
                """);
        page.assertAttribute("ax-dropdown .dropdown-toggle", "aria-expanded", "true");
        page.evaluate("pressKey('End'); pressKey('Enter')");
        page.assertText("ax-dropdown .dropdown-toggle", "優先度 · P3");
        page.assertAttribute("ax-dropdown .dropdown-toggle", "aria-expanded", "false");
        page.click("ax-dropdown .dropdown-toggle");
        page.evaluate("pressKey('ArrowUp'); pressKey('Escape')");
        page.assertAttribute("ax-dropdown .dropdown-toggle", "aria-expanded", "false");
        page.assertAttribute("ax-dropdown .dropdown-item:last-child", "aria-checked", "true");
        checkFocus(page, "ax-dropdown .dropdown-toggle");
        page.click("ax-dropdown .dropdown-toggle");
        page.click("ax-collapse .trigger");
        page.assertAttribute("ax-dropdown .dropdown-toggle", "aria-expanded", "false");
        page.assertAttribute("ax-collapse .trigger", "aria-expanded", "true");
        page.input("ax-collapse input", "Plan");
        page.evaluate("document.querySelector('ax-collapse input').focus(); pressKey('Escape')");
        page.assertAttribute("ax-collapse .trigger", "aria-expanded", "false");
        checkFocus(page, "ax-collapse .trigger");
        page.click("ax-accordion .accordion-button");
        page.evaluate("document.querySelector('ax-accordion button').focus(); pressKey('ArrowDown')");
        String second = "ax-accordion .accordion-item:nth-child(2) button";
        checkFocus(page, second);
        page.click(second);
        page.assertAttribute("ax-accordion button", "aria-expanded", "false");
        page.assertAttribute(second, "aria-expanded", "true");
        page.assertText("ax-accordion .show .accordion-body", "通常の優先度です。今回の作業予定に組み込みます。");
        page.evaluate("pressKey('Escape')");
        page.assertAttribute(second, "aria-expanded", "false");
        page.click("ax-button[lang=en] button");
        page.assertText("ax-dropdown .dropdown-toggle", "Priority · P3");
        page.click("ax-tabs [role=tablist] button:first-child");
        if (!Boolean.TRUE.equals(page.evaluate("""
                document.querySelector('.entry input').value === 'Plan' &&
                document.querySelector('.entry select').value === 'P3'
                """)))
        {
            throw new AssertionError("Settings did not update the task form");
        }
    }

    private static void checkFocus(ComponentFixture<App> page, String selector)
    {
        if (!Boolean.TRUE.equals(page.evaluate("document.activeElement === document.querySelector('" + selector + "')")))
        {
            throw new AssertionError("Expected focus on " + selector);
        }
    }
}
