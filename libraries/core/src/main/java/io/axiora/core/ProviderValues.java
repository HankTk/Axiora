/*
 * Axiora | ProviderValues.java
 * Converts annotation literals and validates provider results before caching them.
 */

package io.axiora.core;

import java.util.Map;
import java.util.function.Function;

final class ProviderValues
{
    private static final Map<Class<?>, Class<?>> BOXES = Map.of(
            int.class, Integer.class, long.class, Long.class, boolean.class, Boolean.class,
            byte.class, Byte.class, short.class, Short.class, char.class, Character.class,
            float.class, Float.class, double.class, Double.class);

    private static final Map<Class<?>, Function<String, ?>> NUMBERS = Map.of(
            Integer.class, Integer::valueOf, Long.class, Long::valueOf,
            Byte.class, Byte::valueOf, Short.class, Short::valueOf,
            Float.class, Float::valueOf, Double.class, Double::valueOf);

    private ProviderValues()
    {
    }

    static Object parse(Class<?> token, String text)
    {
        Class<?> type = BOXES.getOrDefault(token, token);
        if (type.isInstance(text))
        {
            return text;
        }
        if (type == Character.class && text.length() == 1)
        {
            return text.charAt(0);
        }
        if (type == Boolean.class && ("true".equalsIgnoreCase(text) || "false".equalsIgnoreCase(text)))
        {
            return Boolean.valueOf(text);
        }
        if (type.isEnum())
        {
            for (Object constant : type.getEnumConstants())
            {
                if (((Enum<?>) constant).name().equals(text))
                {
                    return constant;
                }
            }
        }
        var number = NUMBERS.get(type);
        if (number != null)
        {
            try
            {
                return number.apply(text);
            }
            catch (NumberFormatException error)
            {
                throw new IllegalArgumentException("Invalid numeric useValue for " + token.getName(), error);
            }
        }
        throw new IllegalArgumentException("Invalid useValue for " + token.getName());
    }

    // Class.cast rejects boxed values for primitive tokens even after a successful type check.
    @SuppressWarnings("unchecked")
    static <T> T check(Class<T> token, Object value)
    {
        if (!BOXES.getOrDefault(token, token).isInstance(value))
        {
            String actual = value == null ? "null" : value.getClass().getName();
            throw new IllegalArgumentException("Provider for " + token.getName() + " returned " + actual);
        }
        return (T) value;
    }
}
