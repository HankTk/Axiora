/*
 * Axiora | FormControl.java
 * Tracks a typed field, validation results, and user interaction state.
 */

package io.axiora.forms;

import io.axiora.reactive.Computed;
import io.axiora.reactive.Signal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static io.axiora.reactive.Signals.*;

public final class FormControl<T>
{
    public final Signal<T> value;
    public final Signal<Boolean> dirty = signal(false);
    public final Signal<Boolean> touched = signal(false);
    private final Signal<String> conversionError = signal(null);
    private final Signal<List<Validator<? super T>>> rules = signal(List.of());
    private final Signal<Integer> resets = signal(0);
    private final T initial;
    public final Computed<String> error = computed(this::validate);
    public final Computed<Boolean> valid = computed(() -> error.get() == null);
    public final Computed<Boolean> invalid = computed(() -> !valid.get());

    @SafeVarargs
    public FormControl(T initial, Validator<? super T>... validators)
    {
        this(initial, signal(initial));
        rules.set(List.of(validators));
    }

    private FormControl(T initial, Signal<T> value)
    {
        this.initial = initial;
        this.value = value;
    }

    public static <T> FormControl<T> wrap(Signal<T> signal)
    {
        return new FormControl<>(signal.get(), signal);
    }

    private String validate()
    {
        String failure = conversionError.get();
        if (failure != null)
        {
            return failure;
        }
        T current = value.get();
        for (var rule : rules.get())
        {
            String key = rule.validate(current);
            if (key != null)
            {
                return key;
            }
        }
        return null;
    }

    /** Return the removal callback so template rules follow their DOM scope. */
    public Runnable addValidator(Validator<? super T> validator)
    {
        Objects.requireNonNull(validator);
        var updated = new ArrayList<>(rules.get());
        updated.add(validator);
        rules.set(List.copyOf(updated));
        return () ->
        {
            var remaining = new ArrayList<>(rules.get());
            remaining.remove(validator);
            rules.set(List.copyOf(remaining));
        };
    }

    public void input(T next)
    {
        dirty.set(true);
        set(next);
    }

    public void set(T next)
    {
        value.set(next);
        if (conversionError.get() != null)
        {
            conversionError.set(null);
            resets.update(version -> version + 1);
        }
    }

    public void rejectInput(String reason)
    {
        dirty.set(true);
        conversionError.set(Objects.requireNonNull(reason));
    }

    /** Discard a conversion failure when the associated draft is replaced or removed. */
    public void clearInputError()
    {
        conversionError.set(null);
    }

    public void markAsTouched()
    {
        touched.set(true);
    }

    /** Read the reset counter so resetting the same value also clears an invalid draft. */
    public T displayValue()
    {
        resets.get();
        return value.get();
    }

    public void reset()
    {
        touched.set(false);
        dirty.set(false);
        set(initial);
        resets.update(version -> version + 1);
    }
}
