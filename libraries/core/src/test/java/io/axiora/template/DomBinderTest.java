/*
 * Axiora | DomBinderTest.java
 * Runs the DOM smoke test under JUnit.
 */

package io.axiora.template;

import org.junit.jupiter.api.Test;

class DomBinderTest
{
    @Test
    void coreDomBehavior() throws Exception
    {
        CoreSmoke.verify();
    }
}
