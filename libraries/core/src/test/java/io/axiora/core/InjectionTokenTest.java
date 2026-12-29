/*
 * Axiora | InjectionTokenTest.java
 * Verifies typed keys, constructor qualifiers, and scoped token resolution.
 */

package io.axiora.core;

import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InjectionTokenTest
{
    public interface Name extends InjectionToken<String>
    {
    }

    public interface Region extends InjectionToken<String>
    {
    }

    public interface Label extends InjectionToken<String>
    {
    }

    public interface Limit extends InjectionToken<Integer>
    {
    }

    public interface Primary extends InjectionToken<Settings>
    {
    }

    public interface Alias extends InjectionToken<Settings>
    {
    }

    @Injectable
    public record Settings(@Inject(Name.class) String name, @Inject(Region.class) String region,
                           @Inject(Limit.class) int limit)
    {
    }

    public record LabelFactory(@Inject(Name.class) String name, @Inject(Region.class) String region)
            implements Supplier<String>
    {
        @Override
        public String get()
        {
            return name + "/" + region;
        }
    }

    @Component(selector = "test-root", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = String.class, useValue = "ordinary"),
                @Provider(provide = Name.class, useValue = "Axiora"),
                @Provider(provide = Region.class, useValue = "Tokyo"),
                @Provider(provide = Limit.class, useValue = "20"),
                @Provider(provide = Label.class, useFactory = LabelFactory.class),
                @Provider(provide = Primary.class, useClass = Settings.class),
                @Provider(provide = Alias.class, useExisting = Primary.class)
            })
    public record Root(@Inject(Name.class) String name, @Inject(Region.class) String region, String ordinary)
    {
    }

    @Component(selector = "test-child", templateUrl = "child.html",
            providers = @Provider(provide = Region.class, useValue = "Osaka"))
    public record Child(@Inject(Name.class) String name, @Inject(Region.class) String region)
    {
    }

    @Test
    void resolvesSameTypeIndependentlyAcrossAllStrategies()
    {
        var root = Injector.forRoot(Root.class);
        assertEquals(new Root("Axiora", "Tokyo", "ordinary"), root.construct(Root.class));
        Settings settings = root.getToken(Primary.class);
        assertEquals(new Settings("Axiora", "Tokyo", 20), settings);
        assertSame(settings, root.getToken(Alias.class));
        assertEquals("Axiora/Tokyo", root.getToken(Label.class));
        assertEquals("ordinary", root.get(String.class));
    }

    @Test
    void overridesOnlyTheNamedKeyAndResolvesFactoriesAtTheirOwner()
    {
        var root = Injector.forRoot(Root.class);
        var child = root.mount(Child.class);
        assertEquals(new Child("Axiora", "Osaka"), child.instance());
        assertEquals("Axiora/Tokyo", child.injector().getToken(Label.class));
        assertEquals("Tokyo", root.getToken(Region.class));
    }

    @Test
    void supportsRuntimeValuesAndRejectsMissingOrMistypedTokens()
    {
        var root = Injector.forRoot(Settings.class, Map.of(Name.class, "demo", String.class, "default"));
        assertEquals("demo", root.getToken(Name.class));
        assertThrows(IllegalArgumentException.class, () -> root.getToken(Region.class));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Settings.class, Map.of(Name.class, 3)));
        assertThrows(IllegalArgumentException.class, () -> Injector.forRoot(Root.class, Map.of(Name.class, "dup")));
    }

    @Injectable
    public record WrongType(@Inject(Name.class) Integer name)
    {
    }

    @Test
    void rejectsAnIncompatibleConstructorParameter()
    {
        var root = Injector.forRoot(Root.class);
        assertThrows(IllegalArgumentException.class, () -> root.get(WrongType.class));
    }
}
