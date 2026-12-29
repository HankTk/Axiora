/*
 * Axiora | ModelBindingTest.java
 * Tests numeric conversion without starting the graphics toolkit.
 */

package io.axiora.template;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ModelBindingTest
{
    @Test
    void convertsEmptyDecimalAndIntegralNumbers()
    {
        assertNull(ModelBinding.number("", Integer.class));
        assertEquals(12, ModelBinding.number("12.0", Integer.class));
        assertEquals(1000L, ModelBinding.number("1e3", Long.class));
        assertEquals(0.25, ModelBinding.number(".25", Double.class));
        assertEquals(new BigDecimal("0.1234567890123456789"),
                ModelBinding.number("0.1234567890123456789", BigDecimal.class));
    }

    @Test
    void rejectsFractionalIntegersOverflowAndNonFiniteValues()
    {
        assertThrows(ArithmeticException.class, () -> ModelBinding.number("2.5", Integer.class));
        assertThrows(ArithmeticException.class, () -> ModelBinding.number("2147483648", Integer.class));
        assertThrows(NumberFormatException.class, () -> ModelBinding.number("1e400", Double.class));
        assertThrows(NumberFormatException.class, () -> ModelBinding.number("NaN", Double.class));
    }
}
