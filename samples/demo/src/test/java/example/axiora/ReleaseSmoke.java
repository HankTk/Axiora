/*
 * Axiora | ReleaseSmoke.java
 * Exercises the user workflow and samples heap use after disposing desktop views.
 */

package example.axiora;

import example.axiora.app.App;
import io.axiora.core.ComponentFixture;
import javafx.application.Platform;
import java.lang.management.ManagementFactory;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class ReleaseSmoke
{
    public static void main(String[] args) throws Exception
    {
        long start = System.nanoTime();
        Platform.startup(() -> Platform.setImplicitExit(false));
        try
        {
            for (int cycle = 1; cycle <= 11; cycle++)
            {
                try (var page = ComponentFixture.mount(App.class))
                {
                    page.assertText(".users .number", "3");
                    if (cycle == 1)
                    {
                        System.out.printf("Startup to first ready DOM %.1f ms%n", (System.nanoTime() - start) / 1e6);
                        workflow(page);
                    }
                    for (int i = 0; i < 5; i++)
                    {
                        page.click(".users .name");
                        page.click("app-user-detail ax-breadcrumb a[href='/users']");
                        page.assertText(".users .number", "3");
                    }
                }
                if (cycle == 1 || cycle == 6 || cycle == 11)
                {
                    var drained = new CountDownLatch(1);
                    Platform.runLater(drained::countDown);
                    if (!drained.await(5, TimeUnit.SECONDS))
                    {
                        throw new AssertionError("JavaFX queue stalled");
                    }
                    System.gc();
                    long bytes = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
                    System.out.printf("Closed %d views, used heap %.2f MiB%n", cycle, bytes / 1048576.0);
                }
            }
        }
        finally
        {
            Platform.exit();
        }
    }

    private static void workflow(ComponentFixture<App> page)
    {
        page.input("#new-user", "<b>Morgan</b>");
        page.dispatch(".users form", "submit");
        page.click(".users li:last-child .name");
        page.await("New user detail", () -> Boolean.TRUE.equals(page.evaluate(
                "document.querySelector('app-user-detail h2')?.textContent.trim() === '<b>Morgan</b>'")));
        page.click("app-user-detail ax-breadcrumb a[href='/users']");
        page.assertText(".users li:last-child .name", "<b>Morgan</b>");
        page.click(".users li:last-child .delete");
        page.assertText(".users .number", "3");
    }
}
