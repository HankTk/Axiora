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
            page.click("ax-button[lang=en] button");
            page.assertText("h1", "Component playground");
            page.assertText(".users .name", "Fixture");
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
                    const modal = document.querySelector('#about-axiora');
                    modal.addEventListener('shown.bs.modal', () => modal.dataset.ready = 'yes', {once: true});
                    modal.addEventListener('hidden.bs.modal', () => modal.dataset.ready = 'no', {once: true});
                    """);
            page.click(".version button");
            page.await("visible Bootstrap modal", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('#about-axiora.show')?.dataset.ready === 'yes' &&
                    getComputedStyle(document.querySelector('#about-axiora')).opacity === '1'
                    """)));
            page.assertText("#about-title", "Axiora について");
            page.click(".modal-footer button");
            page.await("modal backdrop removal", () -> Boolean.TRUE.equals(page.evaluate("""
                    !document.querySelector('.modal-backdrop') &&
                    document.querySelector('#about-axiora').dataset.ready === 'no'
                    """)));
            page.dispatch(".actions .increment", "mouseover");
            page.await("translated Bootstrap tooltip", () -> Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('.tooltip.show .tooltip-inner')?.textContent === '1増やす'
                    """)));
            page.dispatch(".actions .increment", "mouseout");
            page.await("tooltip removal", () -> Boolean.TRUE.equals(page.evaluate("!document.querySelector('.tooltip')")));
            page.click("ax-button[lang=en] button");
            page.assertText("h1", "Component playground");
            page.update(app -> app.router.navigate("/users"));
            page.assertText(".users .number", "2");
            page.click("nav a:last-of-type");
            page.assertText("ax-table p", "No tasks to display.");
            page.input("ax-text-field input", "  ");
            page.click(".entry ax-button button");
            page.assertText("ax-table p", "No tasks to display.");
            page.input("ax-text-field input", "Review");
            page.click(".entry ax-button button");
            page.assertText("ax-table td", "Review");
            page.assertText("ax-table td:last-child", "P2");
            if (!Boolean.TRUE.equals(page.evaluate("""
                    document.querySelector('ax-text-field input').value === '' &&
                    document.querySelector('.entry ax-button button').disabled
                    """)))
            {
                throw new AssertionError("The entry field and button did not reset after adding a task");
            }
            page.click("ax-checkbox input");
            page.assertText("ax-table p", "No tasks to display.");
            page.evaluate("document.querySelector('ax-select select').value = 'P1'");
            page.dispatch("ax-select select", "change");
            page.input("ax-text-field input", "Ship");
            page.click(".entry ax-button button");
            page.assertText("ax-table td", "Ship");
            page.click("ax-button[lang=ja] button");
            page.assertText("ax-table th", "タスク名");
            page.assertText(".entry ax-button button", "追加");
            page.click("ax-checkbox input");
            page.assertText("ax-table tbody tr:first-child td", "Review");
            page.assertText("ax-table tbody tr:last-child td", "Ship");
            verifyControls(page);
        }
        try (var fresh = ComponentFixture.mount(App.class))
        {
            fresh.assertText(".users .number", "3");
        }
    }
    private static void verifyControls(ComponentFixture<App> page)
    {
        page.click("ax-tabs button:nth-child(2)");
        page.click("ax-radio-button input");
        page.click("ax-date-picker .trigger");
        page.click("ax-date-picker .next");
        page.click("ax-date-picker .previous");
        page.click("ax-date-picker .days button:not(:disabled)");
        page.assertText(".examples + output", "P1 · " + java.time.YearMonth.now() + "-01");
        page.click("ax-date-picker .trigger");
        page.click("ax-date-picker .clear");
        page.assertText(".examples + output", "P1 ·");

        page.click("ax-tabs button:last-child");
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
    }
}
