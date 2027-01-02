/*
 * Axiora | ComponentFixture.java
 * Mounts a real WebView from a test thread and scopes provider overrides to one fixture.
 */

package io.axiora.core;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.w3c.dom.Element;
import org.w3c.dom.events.DocumentEvent;
import org.w3c.dom.events.EventTarget;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ComponentFixture<T> implements AutoCloseable
{
    private static final int TIMEOUT_SECONDS = 10;
    private final ConcurrentLinkedQueue<ErrorHandler.Failure> failures = new ConcurrentLinkedQueue<>();
    private final Class<T> type;
    private AxioraView view;
    private Stage stage;

    private ComponentFixture(Class<T> type)
    {
        this.type = type;
    }

    public static <T> ComponentFixture<T> mount(Class<T> type)
    {
        return mount(type, Map.of());
    }

    public static <T> ComponentFixture<T> mount(Class<T> type, Map<Class<?>, ?> overrides)
    {
        if (Platform.isFxApplicationThread())
        {
            throw new IllegalStateException("Mount from a test thread, not the JavaFX Application Thread");
        }
        var fixture = new ComponentFixture<>(type);
        var values = new HashMap<Class<?>, Object>(overrides);
        values.putIfAbsent(ErrorHandler.class, (ErrorHandler) fixture.failures::add);
        try
        {
            fx(() ->
            {
                fixture.view = new AxioraView(type, null, values, true);
                fixture.stage = new Stage();
                fixture.stage.setOpacity(0);
                fixture.stage.setScene(new Scene(fixture.view.view(), 1400, 872));
                fixture.stage.show();
                return null;
            });
            fixture.await("component mount", () -> fx(fixture.view::mounted));
            return fixture;
        }
        catch (RuntimeException | Error failure)
        {
            fixture.close();
            throw failure;
        }
    }

    private static <V> V fx(Supplier<V> action)
    {
        if (Platform.isFxApplicationThread())
        {
            return action.get();
        }
        var task = new FutureTask<>(action::get);
        Platform.runLater(task);
        try
        {
            return task.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        }
        catch (InterruptedException interrupted)
        {
            Thread.currentThread().interrupt();
            throw new AssertionError(interrupted);
        }
        catch (ExecutionException failure)
        {
            throw new AssertionError("JavaFX operation failed", failure.getCause());
        }
        catch (TimeoutException timeout)
        {
            task.cancel(false);
            throw new AssertionError("JavaFX operation timed out", timeout);
        }
    }

    public void update(Consumer<T> action)
    {
        fx(() ->
        {
            action.accept(type.cast(view.controller()));
            return null;
        });
        checkFailures();
    }

    public javafx.scene.image.WritableImage snapshot()
    {
        return fx(() -> view.view().snapshot(null, null));
    }

    /** Resize the fixture window. Await the resulting layout before measuring it. */
    public void setWindowWidth(double width)
    {
        fx(() ->
        {
            stage.setWidth(width);
            return null;
        });
    }

    public Object evaluate(String script)
    {
        Object value = fx(() -> view.view().getEngine().executeScript(script));
        checkFailures();
        return value;
    }

    private Element element(String selector)
    {
        var doc = (JSObject) view.view().getEngine().getDocument();
        if (doc.call("querySelector", selector) instanceof Element element)
        {
            return element;
        }
        throw new AssertionError("Missing element: " + selector);
    }

    public String text(String selector)
    {
        return fx(() -> element(selector).getTextContent().strip());
    }

    public void click(String selector)
    {
        update(component -> ((JSObject) element(selector)).call("click"));
    }

    public void dispatch(String selector, String eventName)
    {
        update(component ->
        {
            Element element = element(selector);
            var event = ((DocumentEvent) element.getOwnerDocument()).createEvent("Event");
            event.initEvent(eventName, true, true);
            ((EventTarget) element).dispatchEvent(event);
        });
    }

    public void input(String selector, String value)
    {
        update(component -> ((JSObject) element(selector)).setMember("value", value));
        dispatch(selector, "input");
    }

    public void assertAttribute(String selector, String name, String expected)
    {
        checkFailures();
        String actual = fx(() -> element(selector).getAttribute(name));
        if (!Objects.equals(actual, expected))
        {
            throw new AssertionError(selector + " [" + name + "] expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public void assertText(String selector, String expected)
    {
        checkFailures();
        String actual = text(selector);
        if (!Objects.equals(actual, expected))
        {
            throw new AssertionError(selector + " expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public void await(String description, BooleanSupplier condition)
    {
        if (Platform.isFxApplicationThread())
        {
            throw new IllegalStateException("Wait from a test thread");
        }
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS);
        while (!condition.getAsBoolean())
        {
            checkFailures();
            if (System.nanoTime() >= deadline)
            {
                throw new AssertionError("Timed out waiting for " + description);
            }
            try
            {
                Thread.sleep(20);
            }
            catch (InterruptedException interrupted)
            {
                Thread.currentThread().interrupt();
                throw new AssertionError(interrupted);
            }
        }
        checkFailures();
    }

    private void checkFailures()
    {
        var failure = failures.poll();
        if (failure != null)
        {
            throw new AssertionError(failure.location() + " " + failure.operation(), failure.cause());
        }
    }

    @Override
    public void close()
    {
        fx(() ->
        {
            if (view != null)
            {
                view.close();
            }
            if (stage != null)
            {
                stage.close();
            }
            return null;
        });
        checkFailures();
    }
}
