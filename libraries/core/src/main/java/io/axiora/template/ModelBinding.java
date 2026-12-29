/*
 * Axiora | ModelBinding.java
 * Converts WebView control values and binds native validation attributes.
 */

package io.axiora.template;

import io.axiora.forms.FormControl;
import io.axiora.forms.Validator;
import io.axiora.forms.Validators;
import io.axiora.reactive.Signal;
import java.util.function.Predicate;
import org.w3c.dom.Element;
import org.w3c.dom.html.HTMLInputElement;
import org.w3c.dom.html.HTMLSelectElement;

import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

final class ModelBinding
{
    private static final Set<Class<?>> NUMBERS = Set.of(Integer.class, Long.class, Double.class,
            Float.class, Short.class, Byte.class, BigDecimal.class);

    private final Element element;
    private final Predicate<HTMLInputElement> badInput;
    private final Class<?> type;
    private boolean reading;
    final FormControl<Object> control;

    @SuppressWarnings("unchecked")
    ModelBinding(Element element, BindingContext context, String name)
    {
        this.element = element;
        this.badInput = context.badInput;
        try
        {
            var field = context.controller.getClass().getField(name);
            if (Modifier.isStatic(field.getModifiers()) || !(field.getGenericType() instanceof ParameterizedType generic)
                    || !(generic.getActualTypeArguments()[0] instanceof Class<?> declared))
            {
                throw new IllegalArgumentException("Expected a typed instance field for axModel: " + name);
            }
            type = declared;
            Object target = field.get(context.controller);
            if (target instanceof FormControl<?> form)
            {
                control = (FormControl<Object>) form;
            }
            else if (target instanceof Signal<?> signal)
            {
                control = FormControl.wrap((Signal<Object>) signal);
            }
            else
            {
                throw new IllegalArgumentException("Expected Signal or FormControl for axModel: " + name);
            }
        }
        catch (ReflectiveOperationException error)
        {
            throw new IllegalArgumentException("Unknown axModel field: " + name, error);
        }
        boolean supported = false;
        if (element instanceof HTMLSelectElement select)
        {
            supported = !select.getMultiple() && (type == String.class || NUMBERS.contains(type));
        }
        else if (element instanceof HTMLInputElement input)
        {
            supported = switch (input.getType())
            {
                case "checkbox" -> type == Boolean.class;
                case "number" -> NUMBERS.contains(type);
                case "text", "email", "password", "tel", "search", "url" -> type == String.class;
                default -> false;
            };
        }
        if (!supported)
        {
            throw new IllegalArgumentException("Unsupported axModel element or value type for " + name
                    + " (" + type.getSimpleName() + ")");
        }
    }

    List<Validator<Object>> constraints()
    {
        var rules = new ArrayList<Validator<Object>>();
        if (element.hasAttribute("required"))
        {
            rules.add(Validators.required());
        }
        if (type == String.class)
        {
            if (element.hasAttribute("minlength"))
            {
                rules.add(Validators.minLength(Integer.parseInt(element.getAttribute("minlength"))));
            }
            if (element.hasAttribute("maxlength"))
            {
                rules.add(Validators.maxLength(Integer.parseInt(element.getAttribute("maxlength"))));
            }
            if (element.hasAttribute("pattern"))
            {
                rules.add(Validators.pattern(element.getAttribute("pattern")));
            }
        }
        if (NUMBERS.contains(type))
        {
            if (element.hasAttribute("min"))
            {
                rules.add(Validators.min(new BigDecimal(element.getAttribute("min"))));
            }
            if (element.hasAttribute("max"))
            {
                rules.add(Validators.max(new BigDecimal(element.getAttribute("max"))));
            }
        }
        return rules;
    }

    void render()
    {
        Object value = control.displayValue();
        // Do not reformat a numeric draft or move the caret during a user edit.
        if (reading)
        {
            return;
        }
        control.clearInputError();
        String text = Expressions.text(value);
        if (element instanceof HTMLSelectElement select)
        {
            select.setValue(text);
        }
        else if (element instanceof HTMLInputElement input)
        {
            if (type == Boolean.class)
            {
                input.setChecked(Boolean.TRUE.equals(value));
            }
            else if (!Objects.equals(input.getValue(), text))
            {
                input.setValue(text);
            }
        }
    }

    void read()
    {
        String text;
        if (element instanceof HTMLSelectElement select)
        {
            text = select.getValue();
        }
        else
        {
            var input = (HTMLInputElement) element;
            if (type == Boolean.class)
            {
                control.input(input.getChecked());
                return;
            }
            text = input.getValue();
            if (type != String.class && text.isEmpty() && badInput.test(input))
            {
                control.rejectInput("number");
                return;
            }
        }
        Object next;
        try
        {
            next = type == String.class ? text : number(text, type);
        }
        catch (ArithmeticException | NumberFormatException failure)
        {
            control.rejectInput("number");
            return;
        }
        reading = true;
        try
        {
            control.input(next);
        }
        finally
        {
            reading = false;
        }
    }

    static Number number(String text, Class<?> type)
    {
        if (text == null || text.isBlank())
        {
            return null;
        }
        var value = new BigDecimal(text);
        if (type == BigDecimal.class)
        {
            return value;
        }
        if (type == Integer.class)
        {
            return value.intValueExact();
        }
        if (type == Long.class)
        {
            return value.longValueExact();
        }
        if (type == Short.class)
        {
            return value.shortValueExact();
        }
        if (type == Byte.class)
        {
            return value.byteValueExact();
        }
        if (type == Float.class && Float.isFinite(value.floatValue()))
        {
            return value.floatValue();
        }
        if (type == Double.class && Double.isFinite(value.doubleValue()))
        {
            return value.doubleValue();
        }
        throw new NumberFormatException("Number outside supported range");
    }
}
