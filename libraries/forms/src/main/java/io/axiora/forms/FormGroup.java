/*
 * Axiora | FormGroup.java
 * Aggregates validation and interaction state across controls.
 */

package io.axiora.forms;

import io.axiora.reactive.Computed;
import java.util.List;

import static io.axiora.reactive.Signals.computed;

public final class FormGroup
{
    private final List<FormControl<?>> controls;
    public final Computed<Boolean> valid;
    public final Computed<Boolean> invalid;
    public final Computed<Boolean> dirty;
    public final Computed<Boolean> touched;

    public FormGroup(FormControl<?>... fields)
    {
        controls = List.of(fields);
        valid = computed(() -> controls.stream().allMatch(field -> field.valid.get()));
        invalid = computed(() -> !valid.get());
        dirty = computed(() -> controls.stream().anyMatch(field -> field.dirty.get()));
        touched = computed(() -> controls.stream().anyMatch(field -> field.touched.get()));
    }

    public boolean validate()
    {
        controls.forEach(FormControl::markAsTouched);
        return valid.get();
    }

    public void reset()
    {
        controls.forEach(FormControl::reset);
    }
}
