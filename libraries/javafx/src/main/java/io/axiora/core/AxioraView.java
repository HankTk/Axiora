/*
 * Axiora | AxioraView.java
 * Loads the UI in a JavaFX WebView and manages DOM bindings.
 */

package io.axiora.core;

import io.axiora.i18n.I18n;
import io.axiora.template.DomBinder;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import org.w3c.dom.Document;
import org.w3c.dom.html.HTMLInputElement;
import org.w3c.dom.Element;
import java.util.Map;

/** Mounts a Java component tree in a JavaFX WebView. Use on the JavaFX application thread. */
public final class AxioraView implements AutoCloseable
{
    private final WebView view;
    private final WebEngine engine;
    private final Object controller;
    private final Injector injector;
    private final ChangeListener<Worker.State> loadListener;
    private DomBinder binder;
    private boolean closed;

    public AxioraView(Class<?> rootType)
    {
        this(rootType, null, Map.of());
    }

    public AxioraView(Class<?> rootType, Map<Class<?>, ?> values)
    {
        this(rootType, null, values);
    }

    public AxioraView(Object controller)
    {
        this(controller.getClass(), controller, Map.of());
    }

    private AxioraView(Class<?> rootType, Object instance, Map<Class<?>, ?> values)
    {
        this(rootType, instance, values, false);
    }

    AxioraView(Class<?> rootType, Object instance, Map<Class<?>, ?> values, boolean overrideProviders)
    {
        if (!Platform.isFxApplicationThread())
        {
            throw new IllegalStateException("Construct AxioraView on the JavaFX application thread");
        }
        injector = Injector.forRoot(rootType, values, overrideProviders);
        ComponentLoader.Page template;
        String operation = null;
        try
        {
            template = ComponentLoader.load(rootType, injector);
            operation = "constructor";
            controller = instance == null ? injector.construct(rootType) : instance;
            injector.manageController(controller);
            operation = "WebView";
            view = new WebView();
            view.setContextMenuEnabled(false);
            engine = view.getEngine();
        }
        catch (RuntimeException | Error error)
        {
            if (operation != null)
            {
                injector.report(rootType, operation, error);
            }
            injector.close();
            throw error;
        }
        // Bundled scripts run in the page without a Java-to-JavaScript bridge.
        loadListener = (observer, oldState, state) ->
        {
            if (state == Worker.State.SUCCEEDED)
            {
                mount();
            }
            else if (state == Worker.State.FAILED)
            {
                Throwable error = engine.getLoadWorker().getException();
                if (error != null)
                {
                    injector.report(rootType, "load", error);
                }
                close();
            }
        };
        engine.getLoadWorker().stateProperty().addListener(loadListener);
        try
        {
            engine.loadContent("""
                <!doctype html>
                <html><head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <style>
                """ + template.css() + """
                </style></head><body>
                <div id="axiora-root" data-ax-host="c0">
                """ + template.html() + """
                </div>
                """ + template.scripts() + """
                </body></html>
                """);
        }
        catch (RuntimeException | Error error)
        {
            injector.report(rootType, "load", error);
            close();
            throw error;
        }
    }

    Object controller()
    {
        return controller;
    }

    boolean mounted()
    {
        return binder != null;
    }

    public I18n i18n()
    {
        return injector.get(I18n.class);
    }

    public WebView view()
    {
        return view;
    }

    // WebKit returns an empty string for both incomplete numbers and empty fields.
    private static boolean badInput(HTMLInputElement input)
    {
        return input instanceof JSObject node
                && node.getMember("validity") instanceof JSObject validity
                && Boolean.TRUE.equals(validity.getMember("badInput"));
    }

    private void mount()
    {
        if (closed)
        {
            return;
        }
        if (binder != null)
        {
            close();
            return;
        }
        Document document = engine.getDocument();
        Element host = document.getElementById("axiora-root");
        if (host == null)
        {
            injector.report(controller.getClass(), "mount", new IllegalStateException("Missing root host"));
            close();
            return;
        }
        try
        {
            binder = new DomBinder(document, host, controller, injector, AxioraView::badInput);
        }
        catch (RuntimeException error)
        {
            close();
            host.setTextContent("Axiora template error: " + error.getMessage());
        }
    }

    @Override
    public void close()
    {
        if (closed)
        {
            return;
        }
        closed = true;
        engine.getLoadWorker().stateProperty().removeListener(loadListener);
        if (binder != null)
        {
            binder.close();
            binder = null;
        }
        injector.close();
        engine.getLoadWorker().cancel();
    }
}
