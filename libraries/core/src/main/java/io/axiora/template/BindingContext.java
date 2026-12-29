/*
 * Axiora | BindingContext.java
 * Resolves template variables and properties and invokes Java actions.
 */

package io.axiora.template;

import io.axiora.core.Component;
import io.axiora.core.Injector;
import io.axiora.i18n.I18n;
import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.lang.reflect.*;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.w3c.dom.html.HTMLInputElement;

final class BindingContext
{
    final Object controller;
    final Injector injector;
    final Predicate<HTMLInputElement> badInput;
    private final BindingContext parent;
    private final Map<String, Object> locals;

    BindingContext(Object controller)
    {
        this(controller, Injector.forRoot(controller.getClass()));
    }

    BindingContext(Object controller, Injector injector)
    {
        this(controller, injector, input -> false);
    }

    BindingContext(Object controller, Injector injector, Predicate<HTMLInputElement> badInput)
    {
        this.badInput = badInput;
        this.controller = controller;
        this.injector = injector;
        this.parent = null;
        this.locals = Map.of();
    }

    private BindingContext(BindingContext parent, Map<String, Object> locals)
    {
        this.badInput = parent.badInput;
        this.controller = parent.controller;
        this.injector = parent.injector;
        this.parent = parent;
        this.locals = locals;
    }

    BindingContext child(Map<String, Object> locals)
    {
        return new BindingContext(this, locals);
    }

    ComponentBindings bindings(Runnable changed)
    {
        return new ComponentBindings(controller, changed);
    }

    Class<?> componentType(String tag)
    {
        if (!tag.contains("-"))
        {
            return null;
        }
        Component owner = controller.getClass().getAnnotation(Component.class);
        if (owner == null)
        {
            return null;
        }
        for (Class<?> type : owner.imports())
        {
            if (!tag.equals(type.getAnnotation(Component.class).selector()))
            {
                continue;
            }
            return type;
        }
        return null;
    }

    Object raw(String name)
    {
        if (locals.containsKey(name))
        {
            return locals.get(name);
        }
        if (parent != null)
        {
            return parent.raw(name);
        }
        try
        {
            Field field = controller.getClass().getField(name);
            if (Modifier.isStatic(field.getModifiers()))
            {
                throw new IllegalArgumentException("Static fields not supported: " + name);
            }
            return field.get(controller);
        }
        catch (ReflectiveOperationException error)
        {
            throw new IllegalArgumentException("Unknown public component field: " + name, error);
        }
    }

    record WritableSignal(Signal<?> signal, Consumer<Object> write)
    {
    }

    WritableSignal writableSignal(String name)
    {
        if (locals.containsKey(name))
        {
            throw new IllegalArgumentException("Cannot write to a template local: " + name);
        }
        if (parent != null)
        {
            return parent.writableSignal(name);
        }
        try
        {
            Field field = controller.getClass().getField(name);
            if (!Modifier.isStatic(field.getModifiers()) && field.get(controller) instanceof Signal<?> signal)
            {
                return new WritableSignal(signal, ComponentBindings.setter(field, signal));
            }
        }
        catch (ReflectiveOperationException error)
        {
            throw new IllegalArgumentException("Expected a public Signal field name: " + name, error);
        }
        throw new IllegalArgumentException("Two-way binding requires a writable Signal: " + name);
    }

    static Object unwrap(Object value)
    {
        if (value instanceof Signal<?> signal)
        {
            return signal.get();
        }
        if (value instanceof Computed<?> computed)
        {
            return computed.get();
        }
        return value;
    }

    Object read(String name)
    {
        return unwrap(raw(name));
    }

    I18n i18n()
    {
        return injector.get(I18n.class);
    }

    Object callValue(String name, List<Object> args)
    {
        if (name.equals("i18n") && !args.isEmpty() && args.getFirst() instanceof String key)
        {
            return i18n().translate(key, args.subList(1, args.size()).toArray());
        }
        Object value = raw(name);
        if (args.isEmpty() && (value instanceof Signal<?> || value instanceof Computed<?>))
        {
            return unwrap(value);
        }
        throw new IllegalArgumentException("Only zero-argument Signal/Computed reads are allowed in template expressions: " + name);
    }

    static Object property(Object target, String name)
    {
        if (target == null)
        {
            return null;
        }
        if (target instanceof Map<?, ?> map)
        {
            return unwrap(map.get(name));
        }
        // Record component access (e.g. user.name) rather than arbitrary Java methods.
        if (target.getClass().isRecord())
        {
            for (RecordComponent component : target.getClass().getRecordComponents())
            {
                if (component.getName().equals(name))
                {
                    try
                    {
                        return unwrap(component.getAccessor().invoke(target));
                    }
                    catch (ReflectiveOperationException error)
                    {
                        throw new IllegalArgumentException("Cannot read record property: " + name, error);
                    }
                }
            }
        }
        try
        {
            Field field = target.getClass().getField(name);
            if (!Modifier.isStatic(field.getModifiers()))
            {
                return unwrap(field.get(target));
            }
        }
        catch (ReflectiveOperationException ignored)
        {
            // Unknown fields produce a clear expression error below.
        }
        throw new IllegalArgumentException("Unknown property: " + name);
    }

    static Object memberCall(Object target, String name, List<Object> args)
    {
        if (!args.isEmpty())
        {
            throw new IllegalArgumentException("Member calls do not accept arguments");
        }
        if (target instanceof List<?> list)
        {
            return switch (name)
            {
                case "size" -> list.size();
                case "isEmpty" -> list.isEmpty();
                default -> throw new IllegalArgumentException("Unsupported List method: " + name);
            };
        }
        if (target instanceof String string)
        {
            return switch (name)
            {
                case "isBlank" -> string.isBlank();
                case "isEmpty" -> string.isEmpty();
                case "length" -> string.length();
                default -> throw new IllegalArgumentException("Unsupported String method: " + name);
            };
        }
        throw new IllegalArgumentException("Unsupported member call: " + name);
    }

    void invokeAction(String name, List<Object> args)
    {
        Method match = null;
        for (Method method : controller.getClass().getMethods())
        {
            if (!method.getName().equals(name) || method.getDeclaringClass() == Object.class
                    || Modifier.isStatic(method.getModifiers()) || method.getReturnType() != void.class
                    || method.isBridge() || method.isSynthetic() || method.getParameterCount() != args.size())
            {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            boolean appropriate = true;
            for (int i = 0; i < args.size(); i++)
            {
                Object arg = args.get(i);
                if (arg == null ? parameters[i].isPrimitive() : !boxed(parameters[i]).isInstance(arg))
                {
                    appropriate = false;
                    break;
                }
            }
            if (appropriate)
            {
                if (match != null)
                {
                    throw new IllegalArgumentException("Ambiguous component action: " + name);
                }
                match = method;
            }
        }
        if (match == null)
        {
            throw new IllegalArgumentException("No matching public void component action: " + name);
        }
        try
        {
            match.invoke(controller, args.toArray());
        }
        catch (InvocationTargetException error)
        {
            Throwable cause = error.getCause();
            if (cause instanceof RuntimeException runtime)
            {
                throw runtime;
            }
            if (cause instanceof Error fatal)
            {
                throw fatal;
            }
            throw new IllegalStateException("Component action failed: " + name, cause);
        }
        catch (ReflectiveOperationException error)
        {
            throw new IllegalArgumentException("Cannot invoke component action: " + name, error);
        }
    }

    private static Class<?> boxed(Class<?> type)
    {
        if (type == int.class)
        {
            return Integer.class;
        }
        if (type == long.class)
        {
            return Long.class;
        }
        if (type == boolean.class)
        {
            return Boolean.class;
        }
        if (type == double.class)
        {
            return Double.class;
        }
        return type;
    }

    @SuppressWarnings("unchecked")
    Signal<String> stringModel(String name)
    {
        Object value = raw(name);
        if (value instanceof Signal<?> signal && signal.get() instanceof String)
        {
            return (Signal<String>) signal;
        }
        throw new IllegalArgumentException("axModel requires a Signal<String>: " + name);
    }
}
