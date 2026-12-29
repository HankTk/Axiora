/*
 * Axiora | ComponentBindings.java
 * Resolves annotated component fields using case-insensitive HTML names.
 */

package io.axiora.template;

import io.axiora.core.EventEmitter;
import io.axiora.core.Input;
import io.axiora.core.Output;
import io.axiora.reactive.Signal;
import io.axiora.reactive.Effect;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

final class ComponentBindings
{
    final Map<String, Consumer<Object>> inputs = new HashMap<>();
    final Map<String, EventEmitter<?>> outputs = new HashMap<>();

    ComponentBindings(Object instance, Runnable changed)
    {
        Map<String, Object> previous = new HashMap<>();
        for (Field field : instance.getClass().getFields())
        {
            Input input = field.getAnnotation(Input.class);
            Output output = field.getAnnotation(Output.class);
            if (input == null && output == null)
            {
                continue;
            }
            if (Modifier.isStatic(field.getModifiers()) || (input != null && output != null))
            {
                throw new IllegalArgumentException("Invalid component binding: " + field);
            }
            String alias = input != null ? input.value() : output.value();
            String name = (alias.isEmpty() ? field.getName() : alias).toLowerCase(Locale.ROOT);
            if (!name.matches("[a-z][a-z0-9-]*"))
            {
                throw new IllegalArgumentException("Invalid binding name: " + name);
            }
            try
            {
                Object value = field.get(instance);
                if (input != null && value instanceof Signal<?> signal)
                {
                    var write = setter(field, signal);
                    Consumer<Object> assign = next -> Effect.untracked(() ->
                    {
                        write.accept(next);
                        boolean first = !previous.containsKey(name);
                        Object last = previous.put(name, next);
                        if (first || !Objects.equals(last, next))
                        {
                            changed.run();
                        }
                    });
                    if (inputs.put(name, assign) != null)
                    {
                        throw new IllegalArgumentException("Duplicate input: " + name);
                    }
                }
                else if (output != null && value instanceof EventEmitter<?> emitter)
                {
                    if (outputs.put(name, emitter) != null)
                    {
                        throw new IllegalArgumentException("Duplicate output: " + name);
                    }
                }
                else
                {
                    throw new IllegalArgumentException("Expected an initialized Signal or EventEmitter: " + field);
                }
            }
            catch (IllegalAccessException error)
            {
                throw new IllegalArgumentException("Cannot read component field: " + field, error);
            }
        }
    }

    @SuppressWarnings("unchecked")
    static Consumer<Object> setter(Field field, Signal<?> signal)
    {
        Type type = field.getGenericType();
        if (type instanceof ParameterizedType signalType)
        {
            type = signalType.getActualTypeArguments()[0];
        }
        else
        {
            type = Object.class;
        }
        if (type instanceof ParameterizedType nested)
        {
            type = nested.getRawType();
        }
        Class<?> expected = type instanceof Class<?> concrete ? concrete : Object.class;
        return value ->
        {
            if (value != null && !expected.isInstance(value))
            {
                throw new IllegalArgumentException("Signal " + field.getName() + " expects " + expected.getTypeName()
                        + ", received " + value.getClass().getTypeName());
            }
            ((Signal<Object>) signal).set(value);
        };
    }
}
