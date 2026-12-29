/*
 * Axiora | Validator.java
 * Returns an error key for an invalid value, or null for a valid value.
 */

package io.axiora.forms;

@FunctionalInterface
public interface Validator<T>
{
    String validate(T value);
}
