/*
 * Axiora | FormControlTest.java
 * Checks validation keys, form state, and reset behavior.
 */

package io.axiora.forms;

import org.junit.jupiter.api.Test;

import static io.axiora.forms.Validators.*;
import static org.junit.jupiter.api.Assertions.*;

class FormControlTest
{
    @Test
    void validatesTextInDeclarationOrder()
    {
        var name = new FormControl<String>("", required(), minLength(2), maxLength(4),
                pattern("[A-Za-z]+"), custom("reserved", text -> !text.equals("root")));
        assertEquals("required", name.error.get());
        name.input("  ");
        assertEquals("required", name.error.get());
        name.input("A");
        assertEquals("minLength", name.error.get());
        name.input("ABCDE");
        assertEquals("maxLength", name.error.get());
        name.input("AB1");
        assertEquals("pattern", name.error.get());
        name.input("root");
        assertEquals("reserved", name.error.get());
        name.input("Alex");
        assertNull(name.error.get());
        assertTrue(name.valid.get());
    }

    @Test
    void handlesOptionalValuesAndInclusiveLimits()
    {
        var field = new FormControl<Integer>(null, min(1), max(5));
        assertTrue(field.valid.get());
        field.set(0);
        assertEquals("min", field.error.get());
        field.set(1);
        assertTrue(field.valid.get());
        field.set(5);
        assertTrue(field.valid.get());
        field.set(6);
        assertEquals("max", field.error.get());
        field.rejectInput("number");
        assertEquals("number", field.error.get());
        assertEquals(6, field.value.get());
        field.reset();
        assertNull(field.value.get());
        assertTrue(field.valid.get());
        var optional = new FormControl<String>("", minLength(3), pattern("[a-z]+"));
        assertTrue(optional.valid.get());
    }

    @Test
    void aggregatesInteractionAndGuardsSubmission()
    {
        var name = new FormControl<String>("", required());
        var accepted = new FormControl<Boolean>(false, required());
        var group = new FormGroup(name, accepted);
        assertTrue(group.invalid.get());
        name.set("Alex");
        assertFalse(group.dirty.get());
        assertFalse(group.touched.get());
        assertFalse(group.validate());
        assertTrue(name.touched.get());
        assertTrue(accepted.touched.get());
        accepted.input(true);
        assertTrue(group.dirty.get());
        assertTrue(group.validate());
        group.reset();
        assertFalse(group.dirty.get());
        assertFalse(group.touched.get());
        assertTrue(group.invalid.get());
        assertEquals("", name.value.get());
        assertFalse(accepted.value.get());
    }

    @Test
    void removesTemporaryRules()
    {
        var field = new FormControl<>("");
        var remove = field.addValidator(required());
        assertTrue(field.invalid.get());
        remove.run();
        assertTrue(field.valid.get());
    }
}
