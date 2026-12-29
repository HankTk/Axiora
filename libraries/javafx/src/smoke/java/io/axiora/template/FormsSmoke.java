/*
 * Axiora | FormsSmoke.java
 * Exercises typed model bindings with real WebKit input, blur, and submit events.
 */

package io.axiora.template;

import io.axiora.forms.FormControl;
import io.axiora.forms.FormGroup;
import io.axiora.reactive.Signal;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static io.axiora.reactive.Signals.signal;

public final class FormsSmoke
{
    public final FormControl<String> name = new FormControl<>("");
    public final FormControl<Integer> age = new FormControl<>(null);
    public final FormControl<Boolean> accepted = new FormControl<>(false);
    public final Signal<Integer> choice = signal(2);
    public final Signal<Integer> units = signal(1);
    public final FormControl<String> color = new FormControl<>("blue");
    public final Signal<List<Integer>> options = signal(List.of(1, 2));
    public final Signal<String> text = signal("before");
    public final Signal<Boolean> enabled = signal(true);
    public final Signal<Double> price = signal(1.5);
    public final FormGroup form = new FormGroup(name, age, accepted);
    private int submissions;

    public void submit()
    {
        if (form.validate())
        {
            submissions++;
            form.reset();
        }
    }

    public static void main(String[] args) throws Exception
    {
        var result = new CompletableFuture<Void>();
        Platform.startup(() ->
        {
            try
            {
                new FormsSmoke().start(result);
            }
            catch (Throwable failure)
            {
                result.completeExceptionally(failure);
            }
        });
        try
        {
            result.get(30, TimeUnit.SECONDS);
            System.out.println("PASS: typed axModel, validation, submit, reset, and disposal");
        }
        finally
        {
            Platform.exit();
        }
    }

    private void start(CompletableFuture<Void> result)
    {
        var engine = new WebEngine();
        engine.getLoadWorker().stateProperty().addListener((observer, previous, state) ->
        {
            if (state == Worker.State.FAILED)
            {
                result.completeExceptionally(engine.getLoadWorker().getException());
            }
            if (state == Worker.State.SUCCEEDED)
            {
                try
                {
                    verify(engine);
                    result.complete(null);
                }
                catch (Throwable failure)
                {
                    result.completeExceptionally(failure);
                }
            }
        });
        engine.loadContent(TemplateCompiler.normalize("""
                <form id="root" novalidate (submit)="submit()">
                    <input id="n" [(axModel)]="name" required minlength="2" maxlength="6" pattern="[A-Z]+">
                    <input id="a" type="number" [(axModel)]="age" min="1" max="99" required>
                    <input id="c" type="checkbox" [(axModel)]="accepted" required>
                    <input id="e" type="checkbox" [(axModel)]="enabled">
                    <input id="t" [(axModel)]="text">
                    <input id="p" type="number" [(axModel)]="price">
                    <input id="u" type="number" [(axModel)]="units">
                    <select id="color" [(axModel)]="color">
                        <option value="red">Red</option>
                        <option value="blue">Blue</option>
                    </select>
                    <select id="s" [(axModel)]="choice">
                        <option *axFor="let id of options(); track id" [value]="id">{{id}}</option>
                    </select>
                    <span id="status">{{form.valid}}/{{name.dirty}}/{{name.touched}}</span>
                </form>
                """));
    }

    private void verify(WebEngine engine)
    {
        var doc = engine.getDocument();
        engine.executeScript("""
                function field(id)
                {
                    return document.getElementById(id);
                }

                function send(id, event)
                {
                    field(id).dispatchEvent(new Event(event, { cancelable: true }));
                }

                function edit(id, value)
                {
                    field(id).value = value;
                    send(id, 'input');
                }
                """);
        try (var binder = new DomBinder(doc, doc.getElementById("root"), this))
        {
            check("2".equals(engine.executeScript("field('s').value")), "initial selection");
            check("blue".equals(engine.executeScript("field('color').value")), "initial string selection");
            engine.executeScript("field('color').value='red'; send('color','change')");
            check("red".equals(color.value.get()), "string selection");
            engine.executeScript("edit('u','1.5')");
            check(units.get() == 1 && "true".equals(doc.getElementById("u").getAttribute("aria-invalid")),
                    "reject fractional integer");
            units.set(3);
            check("false".equals(doc.getElementById("u").getAttribute("aria-invalid")), "programmatic recovery");
            check(Boolean.TRUE.equals(engine.executeScript("field('e').checked")), "initial checkbox");
            check("before".equals(engine.executeScript("field('t').value")), "initial text");
            engine.executeScript("edit('t','after'); field('e').click(); edit('p','2.25')");
            check("after".equals(text.get()) && !enabled.get() && price.get() == 2.25, "signal inputs");
            engine.executeScript("edit('p','3')");
            check("3".equals(engine.executeScript("field('p').value")), "numeric draft");
            engine.executeScript("field('s').value='1'; send('s','change')");
            check(choice.get() == 1, "select conversion");
            choice.set(3);
            options.set(List.of(2, 3));
            check("3".equals(engine.executeScript("field('s').value")), "dynamic options");
            engine.executeScript("edit('n','A'); send('n','blur')");
            check("minLength".equals(name.error.get()), "length rule");
            check("false/true/true".equals(doc.getElementById("status").getTextContent()), "template flags");
            engine.executeScript("edit('n','bad'); send('root','submit')");
            check("pattern".equals(name.error.get()) && submissions == 0 && age.touched.get(), "invalid submit");
            engine.executeScript("edit('a','100')");
            check("max".equals(age.error.get()), "maximum");
            engine.executeScript("edit('a','2.5')");
            check("number".equals(age.error.get()) && age.value.get() == 100, "invalid integer");
            age.set(100);
            check("100".equals(engine.executeScript("field('a').value")), "restore previous model value");
            engine.executeScript("edit('a','')");
            check(age.value.get() == null && "required".equals(age.error.get()), "empty number");
            engine.executeScript("edit('a','24'); edit('n','OK'); field('c').click()");
            check(form.valid.get(), "valid fields");
            engine.executeScript("send('root','submit')");
            check(submissions == 1 && !form.touched.get() && !form.dirty.get(), "successful reset");
            check(Boolean.TRUE.equals(engine.executeScript("!field('c').checked && field('a').value === ''")), "reset DOM");
        }
        engine.executeScript("edit('n','NEW')");
        check(name.value.get().isEmpty() && name.valid.get(), "listener and validator disposal");
    }

    private static void check(boolean condition, String message)
    {
        if (!condition)
        {
            throw new AssertionError(message);
        }
    }
}
