/*
 * Axiora | DomBinder.java
 * Binds DOM content, input values, and events to Java state and actions.
 */

package io.axiora.template;

import io.axiora.core.Injector;
import io.axiora.core.Component;
import io.axiora.router.ActivatedRoute;
import io.axiora.router.CanDeactivate;
import io.axiora.router.RouteGuard;
import io.axiora.router.Router;
import io.axiora.core.OnInit;
import io.axiora.core.OnChanges;
import io.axiora.core.AfterViewInit;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Effect;
import io.axiora.reactive.Signal;
import org.w3c.dom.*;
import org.w3c.dom.events.EventListener;
import org.w3c.dom.events.EventTarget;
import org.w3c.dom.html.HTMLInputElement;
import org.w3c.dom.html.HTMLSelectElement;

import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compiles normalized template directives into Java DOM listeners and effects. */
public final class DomBinder implements AutoCloseable
{
    private static final Pattern INTERPOLATION = Pattern.compile("\\{\\{(.*?)}}", Pattern.DOTALL);
    private static final Pattern FOR = Pattern.compile(
            "let\\s+([A-Za-z_$][\\w$]*)\\s+of\\s+(.+?)(?:;\\s*track\\s+(.+))?", Pattern.DOTALL);
    private static final Set<String> BOOLEAN_ATTRIBUTES =
            Set.of("disabled", "hidden", "checked", "selected", "readonly", "required", "multiple");

    private final Scope root;

    public DomBinder(Document document, Element host, Object controller)
    {
        this(document, host, controller, Injector.forRoot(controller.getClass()), true, input -> false);
    }

    public DomBinder(Document document, Element host, Object controller, Injector injector)
    {
        this(document, host, controller, injector, input -> false);
    }

    /** Allows a renderer to distinguish invalid numeric drafts from empty input. */
    public DomBinder(Document document, Element host, Object controller, Injector injector,
                     Predicate<HTMLInputElement> badInput)
    {
        this(document, host, controller, injector, false, badInput);
    }

    private DomBinder(Document document, Element host, Object controller, Injector injector, boolean ownsInjector,
                      Predicate<HTMLInputElement> badInput)
    {
        var context = new BindingContext(controller, injector, badInput);
        root = new Scope(context);
        if (ownsInjector)
        {
            root.add(injector::close);
        }
        root.add(() -> injector.releaseController(controller));
        try
        {
            root.init();
            Element html = document.getDocumentElement();
            if (html != null && "html".equalsIgnoreCase(html.getTagName()))
            {
                root.watch(() -> html.setAttribute("lang", context.i18n().getLocale().toLanguageTag()));
            }
            bind(host, context, root);
            root.afterView();
        }
        catch (Failure error)
        {
            error.report();
            root.close();
            throw error.original;
        }
        catch (RuntimeException | Error error)
        {
            injector.report(controller.getClass(), "binding", error);
            root.close();
            throw error;
        }
    }

    private static void bind(Node node, BindingContext context, Scope scope)
    {
        String previous = scope.location;
        if (node instanceof Element element && element.hasAttribute("data-ax-source"))
        {
            scope.location = element.getAttribute("data-ax-source");
        }
        try
        {
            scope.run("binding", () -> bindNode(node, context, scope));
        }
        finally
        {
            scope.location = previous;
        }
    }

    private static void bindNode(Node node, BindingContext context, Scope scope)
    {
        if (node.getNodeType() == Node.TEXT_NODE)
        {
            bindText(node, context, scope);
            return;
        }
        if (node.getNodeType() != Node.ELEMENT_NODE)
        {
            return;
        }
        Element element = (Element) node;
        if (element.hasAttribute("data-ax-for"))
        {
            bindFor(element, context, scope);
            return;
        }
        if (element.hasAttribute("data-ax-if"))
        {
            bindIf(element, context, scope);
            return;
        }
        String tag = element.getTagName().toLowerCase(Locale.ROOT);
        if (tag.equals("router-outlet"))
        {
            var outlet = new Outlet(element, context);
            scope.add(outlet::close);
            scope.add(context.injector.get(Router.class).attach(outlet::activate));
            return;
        }
        // Create a child only after structural directives have selected a live instance.
        Class<?> type = context.componentType(tag);
        if (type == null)
        {
            if (element instanceof HTMLSelectElement && element.hasAttribute("data-ax-model"))
            {
                Scope select = new Scope(context);
                select.location = scope.location;
                scope.add(select::close);
                bindElement(element, tag, context, context, select, null);
                return;
            }
            bindElement(element, tag, context, context, scope, null);
            return;
        }
        bindComponent(element, tag, context, scope, type, Map.of());
    }

    private static Object bindComponent(Element element, String tag, BindingContext context, Scope scope,
                                        Class<?> type, Map<Class<?>, ?> values)
    {
        Injector.Mount<?> mount;
        try
        {
            mount = context.injector.mount(type, values);
        }
        catch (RuntimeException error)
        {
            throw new Failure(context.injector, type, "constructor", error, scope.location);
        }
        BindingContext content = new BindingContext(mount.instance(), mount.injector(), context.badInput);
        Scope child = new Scope(content);
        child.location = scope.location;
        scope.add(child::close);
        child.add(mount::close);
        child.run("binding", () ->
                bindElement(element, tag, context, content, child, content.bindings(child::changed)));
        return content.controller;
    }

    private static void bindElement(Element element, String tag, BindingContext context,
                                    BindingContext content, Scope scope, ComponentBindings bindings)
    {
        for (String name : attributeNames(element))
        {
            String value = element.getAttribute(name);
            if (name.equals("data-ax-router-link") || name.equals("data-ax-prop-routerlink"))
            {
                bindLink(element, value, name.equals("data-ax-prop-routerlink"), context, scope);
                continue;
            }
            if (name.startsWith("i18n-"))
            {
                String attribute = name.substring("i18n-".length());
                if (!attribute.matches("placeholder|title|alt|label|aria-(label|description|valuetext|roledescription)"))
                {
                    throw new IllegalArgumentException("Unsupported translated attribute: " + attribute);
                }
                String source = Objects.toString(element.getAttribute(attribute), "");
                var render = translation(value, source);
                scope.watch(() -> element.setAttribute(attribute, render.apply(context)));
                continue;
            }
            if (name.equals("i18n") || element.hasAttribute("i18n-" + name))
            {
                continue;
            }
            if (name.startsWith("data-ax-two-way-"))
            {
                String property = name.substring("data-ax-two-way-".length());
                bindTwoWay(bindings, property, value.trim(), context, scope);
                continue;
            }
            if (bindings != null && bindComponentAttribute(bindings, name, value, context, scope))
            {
                continue;
            }
            if (name.startsWith("data-ax-on-"))
            {
                bindEvent(element, name.substring("data-ax-on-".length()), value, context, scope);
            }
            else if (name.startsWith("data-ax-prop-"))
            {
                bindProperty(element, name.substring("data-ax-prop-".length()), value, context, scope);
            }
            else if (value.contains("{{"))
            {
                java.util.function.Function<BindingContext, String> template = interpolation(value);
                if (template != null)
                {
                    scope.watch(() -> element.setAttribute(name, template.apply(context)));
                }
            }
        }
        if (bindings != null)
        {
            scope.init();
        }
        if (tag.equals("style") || tag.equals("script"))
        {
            return;
        }
        if (element.hasAttribute("i18n"))
        {
            if (children(element).stream().anyMatch(child -> child.getNodeType() == Node.ELEMENT_NODE))
            {
                throw new IllegalArgumentException("Place i18n on text-only elements inside <" + tag + ">");
            }
            var render = translation(element.getAttribute("i18n"), element.getTextContent());
            scope.watch(() -> element.setTextContent(render.apply(content)));
        }
        else
        {
            // The compiler prepends the component template to the caller's markup.
            // A final, static root marked data-ax-content receives the following siblings.
            Element target = null;
            for (Node child : children(element))
            {
                if (target != null)
                {
                    target.appendChild(child);
                    bind(child, context, scope);
                    continue;
                }
                bind(child, content, scope);
                if (bindings != null && child instanceof Element root && root.hasAttribute("data-ax-content"))
                {
                    target = root;
                    // A container may place its single insertion point inside a static wrapper.
                    if (root.hasAttribute("data-ax-nested"))
                    {
                        var descendants = root.getElementsByTagName("*");
                        for (int i = 0; i < descendants.getLength(); i++)
                        {
                            Element candidate = (Element) descendants.item(i);
                            if (candidate.hasAttribute("data-ax-slot"))
                            {
                                target = candidate;
                                break;
                            }
                        }
                    }
                }
            }
        }
        // Initial selection must follow option creation, including repeated options.
        if (element.hasAttribute("data-ax-model"))
        {
            bindModel(element, element.getAttribute("data-ax-model"), context, scope);
        }
        if (bindings != null)
        {
            scope.afterView();
        }
    }

    private static void bindLink(Element element, String source, boolean dynamic, BindingContext context, Scope scope)
    {
        Router router = context.injector.get(Router.class);
        var expression = dynamic ? Expressions.compile(source) : null;
        var render = dynamic ? null : interpolation(source);
        scope.watch(() ->
        {
            String path = expression != null ? Expressions.text(expression.evaluate(context))
                    : render == null ? source : render.apply(context);
            element.setAttribute("data-ax-path", path);
            if (element.getTagName().equalsIgnoreCase("a"))
            {
                element.setAttribute("href", path);
            }
            boolean active = path.equals(router.path.get());
            applyProperty(element, "attr.aria-current", active ? "page" : null);
            applyProperty(element, "class.router-link-active", active);
        });
        listen(element, "click", event ->
        {
            event.preventDefault();
            router.navigate(element.getAttribute("data-ax-path"));
        }, context, scope);
    }

    private static final class Outlet implements AutoCloseable
    {
        private final Element host;
        private final BindingContext context;
        private final Map<String, Element> templates = new HashMap<>();
        private Scope page;
        private Object controller;

        Outlet(Element host, BindingContext context)
        {
            this.host = host;
            this.context = context;
            for (Node node : children(host))
            {
                if (node instanceof Element element)
                {
                    templates.put(element.getTagName().toLowerCase(Locale.ROOT), element);
                }
                host.removeChild(node);
            }
        }

        boolean activate(ActivatedRoute destination)
        {
            Class<?> type = destination.route().component();
            Scope candidate = new Scope(context);
            Class<?> source = controller == null ? type : controller.getClass();
            String operation = "canDeactivate";
            try
            {
                if (controller instanceof CanDeactivate guard && !guard.canDeactivate(destination))
                {
                    return false;
                }
                source = type;
                operation = "canActivate";
                var guard = destination.route().guard();
                if (guard != RouteGuard.class && !context.injector.get(guard).canActivate(destination))
                {
                    return false;
                }

                // Keep the active view intact until the candidate has finished binding.
                operation = "navigation";
                String tag = type.getAnnotation(Component.class).selector();
                Element node = (Element) templates.get(tag).cloneNode(true);
                host.appendChild(node);
                candidate.add(() -> host.removeChild(node));
                Object next = bindComponent(node, tag, context, candidate, type,
                        Map.of(ActivatedRoute.class, destination));
                close();
                page = candidate;
                controller = next;
                return true;
            }
            catch (Failure failure)
            {
                failure.report();
            }
            catch (RuntimeException failure)
            {
                context.injector.report(source, operation, failure);
            }
            finally
            {
                if (page != candidate)
                {
                    candidate.close();
                }
            }
            return false;
        }

        @Override
        public void close()
        {
            if (page != null)
            {
                page.close();
                page = null;
                controller = null;
            }
        }
    }

    private static void bindTwoWay(ComponentBindings bindings, String property, String target,
                                   BindingContext parent, Scope scope)
    {
        if (bindings == null)
        {
            throw new IllegalArgumentException("Two-way binding requires a child component: " + property);
        }
        // HTML normalizes both the input and its corresponding Change event to lowercase.
        var input = bindings.inputs.get(property);
        var output = bindings.outputs.get(property + "change");
        if (input == null || output == null)
        {
            throw new IllegalArgumentException("Expected @Input " + property + " and @Output " + property + "Change");
        }
        var model = parent.writableSignal(target);
        scope.watch(() -> input.accept(model.signal().get()));
        scope.add(output.subscribe(value -> scope.event(parent, property + "Change", () -> model.write().accept(value))));
    }

    private static boolean bindComponentAttribute(ComponentBindings bindings, String name, String source,
                                                  BindingContext parent, Scope scope)
    {
        if (name.startsWith("data-ax-on-"))
        {
            var emitter = bindings.outputs.get(name.substring("data-ax-on-".length()));
            if (emitter == null)
            {
                return false;
            }
            var action = Expressions.compileAction(source);
            scope.add(emitter.subscribe(value -> scope.event(parent, name, () ->
                    action.invoke(parent.child(Collections.singletonMap("$event", value))))));
            return true;
        }

        boolean dynamic = name.startsWith("data-ax-prop-");
        var input = bindings.inputs.get(dynamic ? name.substring("data-ax-prop-".length()) : name);
        if (input == null)
        {
            return false;
        }
        if (dynamic)
        {
            var expression = Expressions.compile(source);
            scope.watch(() -> input.accept(expression.evaluate(parent)));
        }
        else
        {
            var render = interpolation(source);
            if (render == null)
            {
                input.accept(source);
            }
            else
            {
                scope.watch(() -> input.accept(render.apply(parent)));
            }
        }
        return true;
    }

    private static List<Node> children(Node parent)
    {
        List<Node> result = new ArrayList<>();
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling())
        {
            result.add(child);
        }
        return result;
    }

    private static List<String> attributeNames(Element element)
    {
        NamedNodeMap attributes = element.getAttributes();
        List<String> names = new ArrayList<>();
        for (int i = 0; i < attributes.getLength(); i++)
        {
            names.add(attributes.item(i).getNodeName());
        }
        return names;
    }

    private static java.util.function.Function<BindingContext, String> translation(String marker, String source)
    {
        int separator = marker.indexOf("@@");
        String key = (separator < 0 ? marker : marker.substring(separator + 2)).trim();
        return interpolation(source, key.isEmpty() ? source.trim() : key);
    }

    private static java.util.function.Function<BindingContext, String> interpolation(String source)
    {
        return interpolation(source, null);
    }

    private static java.util.function.Function<BindingContext, String> interpolation(String source, String key)
    {
        Matcher matcher = INTERPOLATION.matcher(source);
        List<String> literals = new ArrayList<>();
        List<Expressions.Expr> expressions = new ArrayList<>();
        int start = 0;
        while (matcher.find())
        {
            literals.add(source.substring(start, matcher.start()));
            expressions.add(Expressions.compile(matcher.group(1)));
            start = matcher.end();
        }
        if (source.indexOf("{{", start) >= 0)
        {
            throw new IllegalArgumentException("Unclosed template interpolation: " + source.strip());
        }
        if (expressions.isEmpty())
        {
            return key == null ? null : context -> context.i18n().translateOrDefault(key, source);
        }
        literals.add(source.substring(start));
        return context ->
        {
            Object[] arguments = key == null ? null : new Object[expressions.size()];
            StringBuilder result = new StringBuilder(literals.getFirst());
            for (int i = 0; i < expressions.size(); i++)
            {
                Object value = expressions.get(i).evaluate(context);
                if (arguments != null)
                {
                    arguments[i] = value == null ? "" : value;
                }
                result.append(Expressions.text(value));
                result.append(literals.get(i + 1));
            }
            return key == null ? result.toString()
                    : context.i18n().translateOrDefault(key, result.toString(), arguments);
        };
    }

    private static void bindText(Node node, BindingContext context, Scope scope)
    {
        var render = interpolation(node.getNodeValue());
        if (render != null)
        {
            scope.watch(() -> node.setNodeValue(render.apply(context)));
        }
    }

    private static void bindEvent(Element element, String eventName, String source,
                                  BindingContext context, Scope scope)
    {
        Expressions.Action action = Expressions.compileAction(source);
        listen(element, eventName, event ->
        {
            if (eventName.equals("submit"))
            {
                event.preventDefault();
            }
            action.invoke(context);
        }, context, scope);
    }

    private static void listen(Element element, String eventName, EventListener listener, BindingContext context, Scope scope)
    {
        EventTarget target = (EventTarget) element;
        String location = scope.location;
        EventListener guarded = event -> scope.event(context, eventName, () -> listener.handleEvent(event), location);
        target.addEventListener(eventName, guarded, false);
        // Keep a strong listener reference until disposal; remove it when the node goes away.
        scope.add(() -> target.removeEventListener(eventName, guarded, false));
    }

    private static void bindModel(Element element, String source, BindingContext context, Scope scope)
    {
        var binding = new ModelBinding(element, context, source.trim());
        var control = binding.control;
        for (var rule : binding.constraints())
        {
            scope.add(control.addValidator(rule));
        }
        if (element instanceof HTMLSelectElement)
        {
            scope.refreshSelection = binding::render;
        }
        scope.add(control::clearInputError);
        scope.watch(binding::render);
        boolean explicitInvalid = element.hasAttribute("data-ax-prop-attr.aria-invalid");
        scope.watch(() ->
        {
            boolean invalid = control.invalid.get();
            applyProperty(element, "class.ax-invalid", invalid);
            applyProperty(element, "class.ax-valid", !invalid);
            applyProperty(element, "class.ax-dirty", control.dirty.get());
            applyProperty(element, "class.ax-touched", control.touched.get());
            if (!explicitInvalid)
            {
                element.setAttribute("aria-invalid", Boolean.toString(invalid));
            }
        });
        EventListener listener = event -> binding.read();
        listen(element, "input", listener, context, scope);
        listen(element, "change", listener, context, scope);
        listen(element, "blur", event -> control.markAsTouched(), context, scope);
    }

    private static void bindProperty(Element element, String name, String source,
                                     BindingContext context, Scope scope)
    {
        Expressions.Expr expression = Expressions.compile(source);
        scope.watch(() -> applyProperty(element, name, expression.evaluate(context)));
    }

    private static void applyProperty(Element element, String name, Object value)
    {
        if (name.startsWith("class."))
        {
            String className = name.substring(6);
            LinkedHashSet<String> classes = new LinkedHashSet<>();
            String classNames = Objects.toString(element.getAttribute("class"), "");
            for (String existing : classNames.split("\\s+"))
            {
                if (!existing.isBlank())
                {
                    classes.add(existing);
                }
            }
            if (Expressions.truth(value))
            {
                classes.add(className);
            }
            else
            {
                classes.remove(className);
            }
            element.setAttribute("class", String.join(" ", classes));
        }
        else if (name.startsWith("attr."))
        {
            String attribute = name.substring(5);
            if (value == null)
            {
                element.removeAttribute(attribute);
            }
            else
            {
                element.setAttribute(attribute, Expressions.text(value));
            }
        }
        else if (name.equals("value") && element instanceof HTMLInputElement input)
        {
            String text = Expressions.text(value);
            if (!Objects.equals(input.getValue(), text))
            {
                input.setValue(text);
            }
        }
        else if (name.equals("checked") && element instanceof HTMLInputElement input)
        {
            input.setChecked(Expressions.truth(value));
        }
        else if (BOOLEAN_ATTRIBUTES.contains(name))
        {
            if (Expressions.truth(value))
            {
                element.setAttribute(name, "");
            }
            else
            {
                element.removeAttribute(name);
            }
        }
        else if (value == null)
        {
            element.removeAttribute(name);
        }
        else
        {
            element.setAttribute(name, Expressions.text(value));
        }
    }

    private static void bindIf(Element element, BindingContext context, Scope scope)
    {
        Expressions.Expr condition = Expressions.compile(element.getAttribute("data-ax-if"));
        Structural region = new Structural(element, "data-ax-if", "axiora-if");
        scope.add(region::close);
        scope.watchStructure(() ->
        {
            boolean show = Expressions.truth(condition.evaluate(context));
            if (show && region.instances.isEmpty())
            {
                region.insert(context);
            }
            else if (!show)
            {
                region.clear();
            }
        });
    }

    private static void bindFor(Element element, BindingContext context, Scope scope)
    {
        String source = element.getAttribute("data-ax-for").trim();
        Matcher matcher = FOR.matcher(source);
        if (!matcher.matches())
        {
            throw new IllegalArgumentException("Expected *axFor=\"let item of items()\": " + source);
        }
        String variable = matcher.group(1);
        Expressions.Expr collection = Expressions.compile(matcher.group(2));
        Structural region = new Structural(element, "data-ax-for", "axiora-for");
        scope.add(region::close);
        if (matcher.group(3) != null)
        {
            var key = Expressions.compile(matcher.group(3));
            var rows = new KeyedRows(region, context, variable, key);
            scope.add(rows::close);
            scope.watchStructure(() -> rows.update(collection.evaluate(context)));
            return;
        }
        scope.watchStructure(() ->
        {
            Object value = collection.evaluate(context);
            region.clear();
            if (value == null)
            {
                return;
            }
            if (!(value instanceof Iterable<?> items))
            {
                throw new IllegalArgumentException("axFor requires an Iterable");
            }
            int index = 0;
            for (Object item : items)
            {
                Map<String, Object> locals = new HashMap<>();
                locals.put(variable, item);
                locals.put("$index", index++);
                region.insert(context.child(locals));
            }
        });
    }

    private record Row(Object item, int index)
    {
    }

    private record TrackedRow(Signal<Row> data, Instance instance)
    {
    }

    private static final class KeyedRows implements AutoCloseable
    {
        private final Structural region;
        private final BindingContext context;
        private final String variable;
        private final Expressions.Expr key;
        private LinkedHashMap<Object, TrackedRow> current = new LinkedHashMap<>();

        KeyedRows(Structural region, BindingContext context, String variable, Expressions.Expr key)
        {
            this.region = region;
            this.context = context;
            this.variable = variable;
            this.key = key;
        }

        void update(Object value)
        {
            if (value == null)
            {
                close();
                return;
            }
            if (!(value instanceof Iterable<?> items))
            {
                throw new IllegalArgumentException("axFor requires an Iterable");
            }

            // Validate all keys before touching the live DOM or changing any row inputs.
            var desired = new LinkedHashMap<Object, Row>();
            for (Object item : items)
            {
                int index = desired.size();
                Map<String, Object> locals = new HashMap<>();
                locals.put(variable, item);
                locals.put("$index", index);
                Object id = key.evaluate(context.child(locals));
                if (id == null)
                {
                    throw new IllegalArgumentException("Null axFor key at index " + index);
                }
                Row first = desired.putIfAbsent(id, new Row(item, index));
                if (first != null)
                {
                    throw new IllegalArgumentException("Duplicate axFor key " + id
                            + " at indices " + first.index() + " and " + index);
                }
            }
            Effect.untracked(() -> reconcile(desired));
        }

        private void reconcile(LinkedHashMap<Object, Row> desired)
        {
            var next = new LinkedHashMap<Object, TrackedRow>();
            try
            {
                for (var entry : desired.entrySet())
                {
                    TrackedRow row = current.get(entry.getKey());
                    if (row == null)
                    {
                        // A single write updates the item and index together for every binding.
                        var data = new Signal<>(entry.getValue());
                        var local = context.child(Map.of(
                                variable, new Computed<>(() -> data.get().item()),
                                "$index", new Computed<>(() -> data.get().index())));
                        row = new TrackedRow(data, region.create(local));
                    }
                    next.put(entry.getKey(), row);
                }
            }
            catch (RuntimeException | Error failure)
            {
                for (var entry : next.entrySet())
                {
                    if (!current.containsKey(entry.getKey()))
                    {
                        entry.getValue().instance().close();
                    }
                }
                throw failure;
            }

            Node first = null;
            boolean reorder = false;
            int index = 0;
            for (var entry : current.entrySet())
            {
                Row target = desired.get(entry.getKey());
                if (target == null)
                {
                    entry.getValue().instance().close();
                    continue;
                }
                if (first == null)
                {
                    first = entry.getValue().instance().start();
                }
                reorder |= target.index() != index++;
            }
            current = next;
            // New rows are appended in source order. Appends and removals need no DOM moves.
            if (reorder)
            {
                Node cursor = first;
                for (var row : current.values())
                {
                    Instance instance = row.instance();
                    if (instance.start().isSameNode(cursor))
                    {
                        cursor = instance.end().getNextSibling();
                    }
                    else
                    {
                        instance.moveBefore(cursor);
                    }
                }
            }
            desired.forEach((id, row) -> current.get(id).data().set(row));
        }

        @Override
        public void close()
        {
            for (TrackedRow row : current.reversed().values())
            {
                row.instance().close();
            }
            current.clear();
        }
    }

    /** Owns a structural directive's retained template, anchor and live clones. */
    private static final class Structural implements AutoCloseable
    {
        private final Element template;
        private final Node anchor;
        private final List<Instance> instances = new ArrayList<>();

        Structural(Element element, String directive, String label)
        {
            template = (Element) element.cloneNode(true);
            template.removeAttribute(directive);
            anchor = element.getOwnerDocument().createComment(label);
            element.getParentNode().replaceChild(anchor, element);
        }

        void insert(BindingContext context)
        {
            try
            {
                instances.add(create(context));
            }
            catch (RuntimeException | Error failure)
            {
                clear();
                throw failure;
            }
        }

        Instance create(BindingContext context)
        {
            Node clone = template.cloneNode(true);
            Node parent = anchor.getParentNode();
            // Wrap each clone with stable DOM anchors so nested directives may replace its root.
            Document document = anchor.getOwnerDocument();
            Node start = document.createComment("axiora-start");
            Node end = document.createComment("axiora-end");
            parent.insertBefore(start, anchor);
            parent.insertBefore(clone, anchor);
            parent.insertBefore(end, anchor);
            Scope scope = new Scope(context);
            var instance = new Instance(start, end, scope);
            try
            {
                Effect.untracked(() -> bind(clone, context, scope));
                return instance;
            }
            catch (RuntimeException | Error failure)
            {
                instance.close();
                throw failure;
            }
        }

        void clear()
        {
            for (int i = instances.size() - 1; i >= 0; i--)
            {
                instances.get(i).close();
            }
            instances.clear();
        }

        @Override
        public void close()
        {
            clear();
            if (anchor.getParentNode() != null)
            {
                anchor.getParentNode().removeChild(anchor);
            }
        }
    }

    private record Instance(Node start, Node end, Scope scope) implements AutoCloseable
    {
        void moveBefore(Node before)
        {
            // Nested directives can replace the clone, so move its entire anchored range.
            Node parent = before.getParentNode();
            visit(node -> parent.insertBefore(node, before));
        }

        private void visit(java.util.function.Consumer<Node> action)
        {
            Node node = start;
            while (node != null)
            {
                Node next = node.getNextSibling();
                boolean last = node.isSameNode(end);
                action.accept(node);
                if (last)
                {
                    return;
                }
                node = next;
            }
        }

        @Override
        public void close()
        {
            scope.close();
            Node parent = start.getParentNode();
            if (parent != null)
            {
                visit(parent::removeChild);
            }
        }
    }

    // Carry the innermost failure through nested bindings and report it once.
    private static final class Failure extends RuntimeException
    {
        final Injector injector;
        final Class<?> component;
        final String operation;
        final RuntimeException original;
        final String location;

        Failure(Injector injector, Class<?> component, String operation, RuntimeException original, String location)
        {
            super(original);
            this.injector = injector;
            this.component = component;
            this.operation = operation;
            this.original = original;
            this.location = location;
        }

        void report()
        {
            injector.report(component, operation, original, location);
        }
    }

    private static final class Scope implements AutoCloseable
    {
        private final Deque<Runnable> cleanup = new ArrayDeque<>();
        private final BindingContext context;
        private String location = "";
        private boolean pending;
        private boolean initialized;
        private boolean closed;

        Scope(BindingContext context)
        {
            this.context = context;
        }

        void run(String operation, Runnable work)
        {
            run(operation, work, location);
        }

        void run(String operation, Runnable work, String source)
        {
            try
            {
                work.run();
            }
            catch (Failure error)
            {
                throw error;
            }
            catch (RuntimeException error)
            {
                throw new Failure(context.injector, context.controller.getClass(), operation, error, source);
            }
        }

        void changed()
        {
            if (!initialized)
            {
                pending = true;
            }
            else if (!closed && context.controller instanceof OnChanges hook)
            {
                run("onChanges", hook::onChanges);
            }
        }

        void init()
        {
            initialized = true;
            if (pending)
            {
                changed();
            }
            if (context.controller instanceof OnInit hook)
            {
                run("onInit", hook::onInit);
            }
        }

        void afterView()
        {
            if (context.controller instanceof AfterViewInit hook)
            {
                run("afterViewInit", hook::afterViewInit);
            }
        }

        void event(BindingContext owner, String name, Runnable action)
        {
            event(owner, name, action, location);
        }

        void event(BindingContext owner, String name, Runnable action, String source)
        {
            if (!closed)
            {
                try
                {
                    Effect.untracked(action);
                }
                catch (RuntimeException error)
                {
                    owner.injector.report(owner.controller.getClass(), "event " + name, error, source);
                }
            }
        }

        void add(Runnable dispose)
        {
            if (closed)
            {
                dispose.run();
                return;
            }
            cleanup.addFirst(dispose);
        }

        private Runnable refreshSelection;

        void watchStructure(Runnable work)
        {
            watch(() ->
            {
                work.run();
                if (refreshSelection != null)
                {
                    Effect.untracked(refreshSelection);
                }
            });
        }

        void watch(Runnable work)
        {
            String source = location;
            // Initial failures abort the mount. Later failures leave the watcher available for recovery.
            Effect effect = Effect.create(new Runnable()
            {
                private boolean mounted;

                @Override
                public void run()
                {
                    try
                    {
                        Scope.this.run("binding", work, source);
                        mounted = true;
                    }
                    catch (Failure error)
                    {
                        if (!mounted)
                        {
                            throw error;
                        }
                        error.report();
                    }
                }
            });
            add(effect::close);
        }

        @Override
        public void close()
        {
            if (closed)
            {
                return;
            }
            closed = true;
            Effect.untracked(() ->
            {
                while (!cleanup.isEmpty())
                {
                    try
                    {
                        cleanup.removeFirst().run();
                    }
                    catch (RuntimeException error)
                    {
                        context.injector.report(context.controller.getClass(), "cleanup", error);
                    }
                }
            });
        }
    }

    @Override
    public void close()
    {
        root.close();
    }
}
