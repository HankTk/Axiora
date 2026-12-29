/*
 * Axiora | ProviderStrategyTest.java
 * Checks lazy factories, typed values, aliases, and mixed provider cycles.
 */

package io.axiora.core;

import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ProviderStrategyTest
{
    public interface Config
    {
    }

    public enum Mode
    {
        LOCAL, REMOTE
    }

    public record Settings(String name, int limit, Mode mode) implements Config
    {
    }

    public static class Calls
    {
        int count;
    }

    public record SettingsFactory(String name, int limit, Mode mode, Calls calls) implements Supplier<Settings>
    {
        @Override
        public Settings get()
        {
            calls.count++;
            return new Settings(name, limit, mode);
        }
    }

    @Component(selector = "test-panel", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = Config.class, useExisting = Settings.class),
                @Provider(provide = Settings.class, useFactory = SettingsFactory.class),
                @Provider(provide = String.class, useValue = ""),
                @Provider(provide = int.class, useValue = "12"),
                @Provider(provide = Mode.class, useValue = "LOCAL")
            })
    public static class Panel
    {
    }

    @Test
    void constructsOncePerOwnerWithLocalAndInheritedDependencies()
    {
        Calls calls = new Calls();
        var root = Injector.forRoot(Calls.class, Map.of(Calls.class, calls));
        var first = root.mount(Panel.class).injector();
        var second = root.mount(Panel.class).injector();
        assertEquals(0, calls.count);
        Config alias = first.get(Config.class);
        assertSame(alias, first.get(Settings.class));
        assertSame(alias, first.get(Config.class));
        assertEquals(new Settings("", 12, Mode.LOCAL), alias);
        assertEquals(1, calls.count);
        assertNotSame(alias, second.get(Config.class));
        assertEquals(2, calls.count);
        assertSame(calls, second.get(Calls.class));
    }

    public record RecursiveFactory(Config config) implements Supplier<Settings>
    {
        @Override
        public Settings get()
        {
            throw new AssertionError("A cyclic factory must not run");
        }
    }

    @Component(selector = "test-cycle", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = Config.class, useExisting = Settings.class),
                @Provider(provide = Settings.class, useFactory = RecursiveFactory.class)
            })
    public static class Cycle
    {
    }

    @Test
    void reportsCyclesAcrossAliasesAndFactories()
    {
        var injector = Injector.forRoot(Cycle.class);
        var error = assertThrows(IllegalArgumentException.class, () -> injector.get(Config.class));
        assertTrue(error.getMessage().contains("Config -> Settings -> Config"));
    }

    @Component(selector = "test-conflict", templateUrl = "parent.html",
            providers = @Provider(provide = String.class, useValue = "name", useExisting = String.class))
    public static class Conflict
    {
    }

    @Component(selector = "test-invalid", templateUrl = "parent.html",
            providers = @Provider(provide = boolean.class, useValue = "maybe"))
    public static class Invalid
    {
    }

    @Component(selector = "test-wrong", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = String.class, useValue = "text"),
                @Provider(provide = Config.class, useExisting = String.class)
            })
    public static class WrongAlias
    {
    }

    @Test
    void rejectsConflictsAndMismatchedValues()
    {
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Conflict.class));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Invalid.class));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Panel.class, Map.of(int.class, 2)));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Panel.class, Map.of(Calls.class, 2)));
        var injector = Injector.forRoot(WrongAlias.class);
        assertThrows(IllegalArgumentException.class, () -> injector.get(Config.class));
    }
}
