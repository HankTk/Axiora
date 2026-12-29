/*
 * Axiora | KeyedFocusSmoke.java
 * Verifies focus and selection in a JavaFX WebView after a keyed append.
 */

package io.axiora.template;

import io.axiora.reactive.Signal;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

public final class KeyedFocusSmoke
{
    public final Signal<List<Integer>> items = new Signal<>(IntStream.range(0, 1000).boxed().toList());

    public static void main(String[] args) throws Exception
    {
        var result = new CompletableFuture<Void>();
        Platform.startup(() ->
        {
            try
            {
                new KeyedFocusSmoke().start(result);
            }
            catch (Throwable failure)
            {
                result.completeExceptionally(failure);
            }
        });
        try
        {
            result.get(30, TimeUnit.SECONDS);
            System.out.println("PASS: keyed append preserved focus, selection, and draft text");
        }
        finally
        {
            Platform.exit();
        }
    }

    private void start(CompletableFuture<Void> result)
    {
        var view = new WebView();
        var stage = new Stage();
        stage.setOpacity(0);
        stage.setScene(new Scene(view, 600, 400));
        stage.show();
        var engine = view.getEngine();
        engine.getLoadWorker().stateProperty().addListener((observable, previous, state) ->
        {
            if (state == Worker.State.FAILED)
            {
                result.completeExceptionally(engine.getLoadWorker().getException());
            }
            if (state != Worker.State.SUCCEEDED)
            {
                return;
            }
            var doc = engine.getDocument();
            try (var binder = new DomBinder(doc, doc.getElementById("root"), this))
            {
                engine.executeScript("""
                        window.field = document.querySelectorAll('input')[500];
                        field.value = 'draft';
                        field.focus();
                        field.setSelectionRange(1, 4);
                        """);
                var original = items.get();
                var appended = IntStream.range(0, 1001).boxed().toList();
                long[] samples = new long[21];
                for (int i = 0; i < samples.length; i++)
                {
                    items.set(original);
                    long start = System.nanoTime();
                    items.set(appended);
                    samples[i] = System.nanoTime() - start;
                }
                java.util.Arrays.sort(samples);
                System.out.printf("Keyed append, 1000 rows, median %.3f ms, p95 %.3f ms%n",
                        samples[10] / 1e6, samples[19] / 1e6);
                if (!Boolean.TRUE.equals(engine.executeScript("""
                        document.querySelectorAll('input').length === 1001 &&
                        document.activeElement === field && field.value === 'draft' &&
                        field.selectionStart === 1 && field.selectionEnd === 4
                        """)))
                {
                    throw new AssertionError("The active input or its selection changed");
                }
                items.set(List.of(501, 500, 499));
                if (!Boolean.TRUE.equals(engine.executeScript("""
                        document.querySelectorAll('input')[1] === field && field.value === 'draft'
                        """)))
                {
                    throw new AssertionError("Reordering replaced the edited input");
                }
            }
            catch (Throwable failure)
            {
                result.completeExceptionally(failure);
                return;
            }
            result.complete(null);
        });
        engine.loadContent(TemplateCompiler.normalize("""
                <html><body><div id="root"><input *axFor="let id of items(); track id"></div></body></html>
                """));
    }
}
