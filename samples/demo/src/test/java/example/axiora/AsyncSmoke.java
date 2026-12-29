/*
 * Axiora | AsyncSmoke.java
 * Checks virtual-thread delivery and user lookup transitions in the actual WebView.
 */

package example.axiora;

import example.axiora.app.App;
import io.axiora.async.Background;
import io.axiora.async.UiExecutor;
import io.axiora.core.ComponentFixture;
import javafx.application.Platform;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public final class AsyncSmoke
{
    private final UiExecutor ui = new UiExecutor();
    private ComponentFixture<App> page;

    public static void main(String[] args) throws Exception
    {
        var smoke = new AsyncSmoke();
        Platform.startup(() ->
        {
            Platform.setImplicitExit(false);
        });
        try
        {
            smoke.verify();
            System.out.println("PASS: virtual thread, JavaFX delivery, cancel, retry, success, navigation, and failure");
        }
        finally
        {
            Platform.exit();
        }
    }

    private void verify() throws Exception
    {
        boolean delivered = Background.submit(() -> Thread.currentThread().isVirtual())
                .thenApplyAsync(virtual -> virtual && Platform.isFxApplicationThread(), ui)
                .get(5, TimeUnit.SECONDS);
        if (!delivered)
        {
            throw new AssertionError("Unexpected executor thread");
        }
        try (var fixture = ComponentFixture.mount(App.class))
        {
            page = fixture;
            page.click("ax-button[lang=en] button");
            verifyLookup();
        }
    }

    private void verifyLookup()
    {
        await("document.querySelectorAll('.users .name').length === 3");
        check("""
                document.querySelector('.users .name').click();
                window.detail = () => document.querySelector('app-user-detail');
                window.action = () => detail().querySelector('button');
                detail().querySelector('ax-spinner .spinner-border-sm') !== null &&
                detail().querySelectorAll('[aria-busy=true] ax-placeholder [aria-hidden=true] .placeholder').length === 2 &&
                action().textContent.trim() === 'Cancel'
                """);
        check("action().click(); detail().textContent.includes('Loading cancelled.')");
        check("!detail().querySelector('ax-placeholder')");
        check("action().click(); action().textContent.trim() === 'Cancel'");
        await("detail().textContent.includes('Alex') && action().textContent.trim() === 'Reload'");
        check("!detail().querySelector('ax-placeholder')");
        check("""
                action().click();
                detail().querySelector("ax-breadcrumb a[href='/users']").click();
                document.querySelector('.users .delete').click();
                document.querySelector('nav button').click();
                action().textContent.trim() === 'Cancel'
                """);
        await("detail().textContent.includes('This user is no longer available.')");
        page.assertText("ax-alert .alert-danger", "This user is no longer available.");
        check("action().textContent.trim() === 'Try again'");
        page.click("ax-button[lang=ja] button");
        check("action().textContent.trim() === '再試行'");
    }

    private void check(String script)
    {
        if (!Boolean.TRUE.equals(page.evaluate(script)))
        {
            throw new AssertionError(script);
        }
    }

    private void await(String script)
    {
        page.await(script, () -> Boolean.TRUE.equals(page.evaluate(script)));
    }
}
