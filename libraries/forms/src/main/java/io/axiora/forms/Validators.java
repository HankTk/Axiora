/*
 * Axiora | Validators.java
 * Supplies reusable form rules with stable translation keys.
 */

package io.axiora.forms;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class Validators
{
    private Validators()
    {
    }

    public static Validator<Object> required()
    {
        return custom("required", value -> value != null && !Boolean.FALSE.equals(value)
                && !value.toString().isBlank());
    }

    public static Validator<Object> minLength(int limit)
    {
        if (limit < 0)
        {
            throw new IllegalArgumentException("Negative minimum length");
        }
        return custom("minLength", value -> empty(value) || value.toString().length() >= limit);
    }

    public static Validator<Object> maxLength(int limit)
    {
        if (limit < 0)
        {
            throw new IllegalArgumentException("Negative maximum length");
        }
        return custom("maxLength", value -> empty(value) || value.toString().length() <= limit);
    }

    public static Validator<Object> min(Number limit)
    {
        BigDecimal bound = new BigDecimal(limit.toString());
        return custom("min", value -> empty(value) || new BigDecimal(value.toString()).compareTo(bound) >= 0);
    }

    public static Validator<Object> max(Number limit)
    {
        BigDecimal bound = new BigDecimal(limit.toString());
        return custom("max", value -> empty(value) || new BigDecimal(value.toString()).compareTo(bound) <= 0);
    }

    public static Validator<Object> pattern(String expression)
    {
        Pattern pattern = Pattern.compile(expression);
        return custom("pattern", value -> empty(value) || pattern.matcher(value.toString()).matches());
    }

    public static <T> Validator<T> custom(String key, Predicate<? super T> accepts)
    {
        Objects.requireNonNull(key);
        Objects.requireNonNull(accepts);
        return value -> accepts.test(value) ? null : key;
    }

    private static boolean empty(Object value)
    {
        return value == null || value.toString().isEmpty();
    }
}
