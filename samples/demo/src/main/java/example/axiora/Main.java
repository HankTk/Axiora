/*
 * Axiora | Main.java
 * Initializes the JavaFX window and manages application startup and shutdown.
 */

package example.axiora;

import example.axiora.app.App;
import io.axiora.core.AxioraView;
import io.axiora.reactive.Effect;
import java.util.Locale;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application
{
    private AxioraView axiora;
    private Effect windowTitle;
    private boolean checking;
    private boolean verified;

    @Override
    public void start(Stage stage)
    {
        axiora = new AxioraView(App.class);
        var messages = axiora.i18n();
        if (!messages.getLocale().getLanguage().equals("ja"))
        {
            messages.setLocale(Locale.ENGLISH);
        }
        windowTitle = Effect.create(() -> stage.setTitle(messages.translate("window.title")));
        stage.getIcons().add(new Image(Main.class.getResource("/axiora.png").toExternalForm()));
        stage.setScene(new Scene(axiora.view()));
        stage.setWidth(1400);
        stage.setHeight(900);
        stage.setMinWidth(570);
        stage.setMinHeight(560);
        checking = getParameters().getRaw().contains("--smoke-test");
        if (checking)
        {
            stage.setOpacity(0);
            verifyDistribution();
        }
        stage.show();
    }

    private void verifyDistribution()
    {
        var engine = axiora.view().getEngine();
        engine.getLoadWorker().stateProperty().addListener((property, previous, state) ->
        {
            if (state == Worker.State.SUCCEEDED)
            {
                try
                {
                    axiora.i18n().setLocale(Locale.JAPANESE);
                    verified = Boolean.TRUE.equals(engine.executeScript("""
                            document.querySelector('.actions .primary').click();
                            document.querySelector('.display strong').textContent.trim() === '1' &&
                            document.querySelector('h1').textContent.trim() === 'コンポーネントのデモ' &&
                            document.querySelectorAll('.users .name').length === 3 &&
                            getComputedStyle(document.querySelector('.workspace')).display === 'flex' &&
                            typeof bootstrap.Modal === 'function'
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

    @Override
    public void stop()
    {
        if (windowTitle != null)
        {
            windowTitle.close();
        }
        if (axiora != null)
        {
            axiora.close();
        }
        if (checking)
        {
            if (!verified)
            {
                throw new AssertionError("Packaged demo verification failed");
            }
            System.out.println("PASS: packaged demo, localized resources, Bootstrap, and event handling");
        }
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}
