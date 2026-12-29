/*
 * Axiora | Launcher.java
 * Runs a standalone component using only published dependencies.
 */

package sample;

import io.axiora.core.AxioraView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sample.counter.Counter;

public final class Launcher
{
    public static void main(String[] args)
    {
        Application.launch(Desktop.class, args);
    }

    public static final class Desktop extends Application
    {
        private AxioraView view;
        private boolean checking;
        private boolean verified;

        @Override
        public void start(Stage stage)
        {
            view = new AxioraView(Counter.class);
            stage.setScene(new Scene(view.view(), 420, 300));
            stage.setTitle("Axiora Counter");
            checking = getParameters().getRaw().contains("--smoke-test");
            if (checking)
            {
                stage.setOpacity(0);
                var engine = view.view().getEngine();
                engine.getLoadWorker().stateProperty().addListener((property, previous, state) ->
                {
                    if (state == Worker.State.SUCCEEDED)
                    {
                        try
                        {
                            verified = Boolean.TRUE.equals(engine.executeScript("""
                                    document.querySelector('button').click();
                                    document.querySelector('output').textContent.trim() === '1' &&
                                    getComputedStyle(document.querySelector('output')).fontSize === '48px'
                                    """));
                        }
                        finally
                        {
                            Platform.exit();
                        }
                    }
                    else if (state == Worker.State.FAILED)
                    {
                        Platform.exit();
                    }
                });
            }
            stage.show();
        }

        @Override
        public void stop()
        {
            view.close();
            if (checking)
            {
                if (!verified)
                {
                    throw new AssertionError("Published component failed to render or update");
                }
                System.out.println("PASS: counter template, CSS, and click");
            }
        }
    }
}
