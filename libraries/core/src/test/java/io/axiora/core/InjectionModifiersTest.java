/*
 * Axiora | InjectionModifiersTest.java
 * Exercises constructor lookup boundaries, optional values, and provider failures.
 */

package io.axiora.core;

import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InjectionModifiersTest
{
    public interface Name extends InjectionToken<String>
    {
    }

    @Injectable
    public static class ViewService
    {
    }

    @Component(selector = "test-root", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = Name.class, useValue = "root"),
                @Provider(provide = Integer.class, useValue = "42")
            })
    public record Root(@Optional @SkipSelf @Inject(Name.class) String outside)
    {
    }

    @Component(selector = "test-parent", templateUrl = "parent.html",
            providers = @Provider(provide = Name.class, useValue = "parent"))
    public static class Parent
    {
    }

    @Component(selector = "test-child", templateUrl = "child.html",
            providers = @Provider(provide = Name.class, useValue = "child"))
    public record Child(
            @Self @Inject(Name.class) String local,
            @SkipSelf @Inject(Name.class) String inherited,
            @Host @Inject(Name.class) String nearest,
            @Host @SkipSelf @Inject(Name.class) String hostOnly,
            @Optional @Host Integer hidden,
            @SkipSelf Integer fromRoot)
    {
    }

    @Test
    void combinesTokenSelectionWithIndependentLookupBoundaries()
    {
        var root = Injector.forRoot(Root.class);
        assertNull(root.construct(Root.class).outside());
        var parent = root.mount(Parent.class).injector();
        var child = parent.createComponent(Child.class);
        assertEquals(new Child("child", "parent", "child", "parent", null, 42), child);
    }

    @Component(selector = "test-empty", templateUrl = "child.html")
    public record Empty(
            @Optional @Self @Inject(Name.class) String local,
            @Host @Inject(Name.class) String inherited,
            @Optional @Host ViewService hidden,
            ViewService shared)
    {
    }

    @Component(selector = "test-leaf", templateUrl = "child.html")
    public record Leaf(
            @Host @Optional @Inject(Name.class) String blocked,
            @SkipSelf @Inject(Name.class) String inherited)
    {
    }

    @Test
    void emptyComponentsStillDefineBoundariesAndCachedServicesStayViewScoped()
    {
        var root = Injector.forRoot(Root.class);
        var service = root.get(ViewService.class);
        var empty = root.mount(Empty.class);
        assertNull(empty.instance().local());
        assertEquals("root", empty.instance().inherited());
        assertNull(empty.instance().hidden());
        assertSame(service, empty.instance().shared());
        assertEquals(new Leaf(null, "root"), empty.injector().createComponent(Leaf.class));
    }

    @Injectable
    public record LocalService(@SkipSelf @Inject(Name.class) String name)
    {
    }

    public record LocalFactory(@Self @Inject(Name.class) String name) implements Supplier<String>
    {
        @Override
        public String get()
        {
            return name;
        }
    }

    @Component(selector = "test-owner", templateUrl = "parent.html",
            providers =
            {
                @Provider(provide = Name.class, useValue = "owner"),
                @Provider(provide = LocalService.class),
                @Provider(provide = String.class, useFactory = LocalFactory.class)
            })
    public static class Owner
    {
    }

    @Test
    void servicesAndFactoriesStartAtTheirDeclaringComponent()
    {
        var root = Injector.forRoot(Root.class);
        var owner = root.mount(Owner.class).injector();
        var requester = owner.mount(Parent.class).injector();
        assertEquals("root", requester.get(LocalService.class).name());
        assertEquals("owner", requester.get(String.class));
    }

    @Injectable
    public record Broken(String missing)
    {
    }

    @Injectable
    public record OptionalService(@Optional Broken broken)
    {
    }

    @Injectable
    public record OptionalPrimitive(@Optional int count)
    {
    }

    @Injectable
    public record Conflicting(@Self @SkipSelf @Optional String text)
    {
    }

    @Injectable
    public record ConflictingHost(@Self @Host @Optional String text)
    {
    }

    @Component(selector = "test-required", templateUrl = "child.html")
    public record Required(@Self Integer count)
    {
    }

    @Test
    void optionalDoesNotHideBrokenProvidersOrInvalidParameters()
    {
        var root = Injector.forRoot(Root.class);
        var error = assertThrows(IllegalArgumentException.class, () -> root.get(OptionalService.class));
        assertTrue(error.getMessage().contains("java.lang.String"));
        assertThrows(IllegalArgumentException.class, () -> root.get(OptionalPrimitive.class));
        assertThrows(IllegalArgumentException.class, () -> root.get(Conflicting.class));
        assertThrows(IllegalArgumentException.class, () -> root.get(ConflictingHost.class));
        assertThrows(IllegalArgumentException.class, () -> root.createComponent(Required.class));
    }
}
