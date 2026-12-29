/*
 * Axiora | Injector.java
 * Resolves constructor dependencies in the nearest component or view scope.
 */

package io.axiora.core;

import io.axiora.router.Router;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class Injector implements AutoCloseable
{
    private final Injector parent;
    private final DestroyRef lifetime = new DestroyRef();
    private final Set<Object> owned = Collections.newSetFromMap(new IdentityHashMap<>());
    private final LinkedHashSet<Injector> children = new LinkedHashSet<>();
    private final Class<?> owner;
    private ErrorHandler handler = ErrorHandler::log;
    private Object controller;
    private boolean closed;
    private final Map<Class<?>, Supplier<?>> providers = new HashMap<>();
    private final Map<Class<?>, Object> services = new HashMap<>();
    private final Set<Class<?>> resolving = new LinkedHashSet<>();

    public Injector()
    {
        this(null, Object.class);
    }

    private Injector(Injector parent, Class<?> owner)
    {
        this.parent = parent;
        this.owner = owner;
        providers.put(DestroyRef.class, () -> lifetime);
        Component component = owner.getAnnotation(Component.class);
        if (component == null)
        {
            return;
        }
        for (Provider provider : component.providers())
        {
            Class<?> token = provider.provide();
            if (providers.putIfAbsent(token, strategy(provider)) != null)
            {
                throw new IllegalArgumentException("Duplicate provider for " + token.getName());
            }
        }
    }

    // The key identifies the binding. Its value type controls conversion and validation.
    private static Class<?> valueType(Class<?> key)
    {
        if (!InjectionToken.class.isAssignableFrom(key))
        {
            return key;
        }
        for (var base : key.getGenericInterfaces())
        {
            if (base instanceof ParameterizedType token && token.getRawType() == InjectionToken.class)
            {
                var argument = token.getActualTypeArguments()[0];
                if (argument instanceof Class<?> type)
                {
                    return type;
                }
                if (argument instanceof ParameterizedType nested && nested.getRawType() instanceof Class<?> raw)
                {
                    return raw;
                }
            }
        }
        throw new IllegalArgumentException("Expected a direct InjectionToken<T> with a concrete type: " + key.getName());
    }

    private Supplier<?> strategy(Provider provider)
    {
        Class<?> token = provider.provide();
        Class<?> expected = valueType(token);
        String[] values = provider.useValue();
        int strategies = (provider.useClass() == void.class ? 0 : 1)
                + (provider.useFactory() == void.class ? 0 : 1)
                + (provider.useExisting() == void.class ? 0 : 1) + values.length;
        if (strategies > 1 || token == void.class)
        {
            throw new IllegalArgumentException("Invalid provider strategies for " + token.getName());
        }
        if (values.length == 1)
        {
            Object literal = ProviderValues.parse(expected, values[0]);
            return () -> literal;
        }
        if (provider.useExisting() != void.class)
        {
            return () -> resolve(provider.useExisting());
        }
        if (provider.useFactory() != void.class)
        {
            Class<?> factory = provider.useFactory();
            if (!Supplier.class.isAssignableFrom(factory))
            {
                throw new IllegalArgumentException("Provider factory must implement Supplier: " + factory.getName());
            }
            return () -> own(own(construct(factory.asSubclass(Supplier.class))).get());
        }
        Class<?> implementation = provider.useClass() == void.class ? expected : provider.useClass();
        if (!expected.isAssignableFrom(implementation))
        {
            throw new IllegalArgumentException(implementation.getName() + " is not assignable to " + expected.getName());
        }
        if (!implementation.isAnnotationPresent(Injectable.class) || implementation.isInterface()
                || Modifier.isAbstract(implementation.getModifiers()))
        {
            throw new IllegalArgumentException("Expected a concrete @Injectable provider: " + implementation.getName());
        }
        return () -> own(construct(implementation));
    }

    /** The view owns root providers and automatically discovered injectable services. */
    public static Injector forRoot(Class<?> rootType)
    {
        return forRoot(rootType, Map.of());
    }

    /** Adds prebuilt values before constructing the root controller. */
    public static Injector forRoot(Class<?> rootType, Map<Class<?>, ?> values)
    {
        return forRoot(rootType, values, false);
    }

    static Injector forRoot(Class<?> rootType, Map<Class<?>, ?> values, boolean overrideProviders)
    {
        Injector root = new Injector(null, rootType);
        Component component = rootType.getAnnotation(Component.class);
        if (component != null && component.routes() != void.class)
        {
            var router = new Router(component.routes());
            if (root.providers.putIfAbsent(Router.class, () -> router) != null)
            {
                throw new IllegalArgumentException("Duplicate Router provider");
            }
        }
        if (overrideProviders)
        {
            if (values.containsKey(DestroyRef.class))
            {
                throw new IllegalArgumentException("DestroyRef belongs to its injector");
            }
            root.providers.keySet().removeAll(values.keySet());
        }
        root.addValues(values);
        if (root.providers.containsKey(ErrorHandler.class))
        {
            try
            {
                root.handler = root.get(ErrorHandler.class);
            }
            catch (RuntimeException failure)
            {
                root.close();
                throw failure;
            }
        }
        return root;
    }

    private void addValues(Map<Class<?>, ?> values)
    {
        values.forEach((token, value) ->
        {
            ProviderValues.check(valueType(token), value);
            if (providers.putIfAbsent(token, () -> value) != null)
            {
                throw new IllegalArgumentException("Duplicate provider for " + token.getName());
            }
        });
    }

    public record Mount<T>(T instance, Injector injector) implements AutoCloseable
    {
        @Override
        public void close()
        {
            injector.close();
        }
    }

    public <T> Mount<T> mount(Class<T> type)
    {
        return mount(type, Map.of());
    }

    public <T> Mount<T> mount(Class<T> type, Map<Class<?>, ?> values)
    {
        Component component = type.getAnnotation(Component.class);
        if (component == null)
        {
            throw new IllegalArgumentException("Missing @Component: " + type.getName());
        }
        // Even an empty component defines a boundary for Self, SkipSelf, and Host.
        ensureOpen();
        Injector scope = new Injector(this, type);
        children.add(scope);
        try
        {
            scope.addValues(values);
            T instance = scope.construct(type);
            scope.manageController(instance);
            return new Mount<>(instance, scope);
        }
        catch (RuntimeException | Error failure)
        {
            scope.close();
            throw failure;
        }
    }

    public <T> T createComponent(Class<T> type)
    {
        return mount(type).instance();
    }

    public <T> T get(Class<T> type)
    {
        if (InjectionToken.class.isAssignableFrom(type))
        {
            throw new IllegalArgumentException("Use getToken for " + type.getName());
        }
        return ProviderValues.check(type, resolve(type));
    }

    @SuppressWarnings("unchecked")
    public <T> T getToken(Class<? extends InjectionToken<T>> token)
    {
        // resolve checks the declared value type before caching the result.
        return (T) resolve(token);
    }

    private Object argument(Parameter parameter)
    {
        Inject inject = parameter.getAnnotation(Inject.class);
        Class<?> key = inject == null ? parameter.getType() : inject.value();
        boolean optional = parameter.isAnnotationPresent(Optional.class);
        boolean self = parameter.isAnnotationPresent(Self.class);
        boolean skipSelf = parameter.isAnnotationPresent(SkipSelf.class);
        boolean host = parameter.isAnnotationPresent(Host.class);
        if (self && (skipSelf || host))
        {
            throw new IllegalArgumentException("@Self cannot be combined with @SkipSelf or @Host: " + parameter);
        }

        Injector start = skipSelf ? parent : this;
        Injector limit = self ? this : host ? (parent == null ? this : parent) : null;
        Object value = lookup(key, start, limit, optional);
        if (value == null)
        {
            if (parameter.getType().isPrimitive())
            {
                throw new IllegalArgumentException("Missing @Optional dependency requires a boxed type: " + parameter);
            }
            return null;
        }
        return ProviderValues.check(parameter.getType(), value);
    }

    private Object resolve(Class<?> type)
    {
        ensureOpen();
        return lookup(type, this, null, false);
    }

    // A non-null limit is inclusive and excludes implicit view-level services.
    private static Object lookup(Class<?> type, Injector start, Injector limit, boolean optional)
    {
        for (Injector scope = start; scope != null; scope = scope.parent)
        {
            if (scope.providers.containsKey(type))
            {
                return scope.provide(type);
            }
            if (scope == limit)
            {
                break;
            }
            if (scope.parent == null && !type.isInterface() && type.isAnnotationPresent(Injectable.class))
            {
                return scope.provide(type);
            }
        }
        // A missing key is optional. Errors from a registered provider must propagate.
        if (optional)
        {
            return null;
        }
        if (limit != null || start == null)
        {
            throw new IllegalArgumentException("No provider in the requested scopes for " + type.getName());
        }
        if (InjectionToken.class.isAssignableFrom(type))
        {
            throw new IllegalArgumentException("No provider for injection token: " + type.getName());
        }
        if (type.isInterface())
        {
            throw new IllegalArgumentException("No provider for interface: " + type.getName());
        }
        throw new IllegalArgumentException("Missing @Injectable: " + type.getName());
    }

    private Object provide(Class<?> type)
    {
        Object existing = services.get(type);
        if (existing != null)
        {
            return existing;
        }
        Supplier<?> provider = providers.get(type);
        if (provider == null)
        {
            provider = () -> own(construct(type));
        }

        // Track tokens so cycles through aliases and factory dependencies are detected too.
        if (!resolving.add(type))
        {
            String path = resolving.stream().map(Class::getSimpleName).collect(Collectors.joining(" -> "));
            throw new IllegalArgumentException("Circular dependency: " + path + " -> " + type.getSimpleName());
        }
        try
        {
            Object service = ProviderValues.check(valueType(type), provider.get());
            services.put(type, service);
            return service;
        }
        finally
        {
            resolving.remove(type);
        }
    }

    <T> T construct(Class<T> type)
    {
        var constructors = type.getConstructors();
        if (!Modifier.isPublic(type.getModifiers()) || Modifier.isAbstract(type.getModifiers())
                || constructors.length != 1)
        {
            throw new IllegalArgumentException("Expected a public concrete class with one public constructor: "
                    + type.getName());
        }
        try
        {
            var constructor = constructors[0];
            var parameters = constructor.getParameters();
            Object[] arguments = new Object[parameters.length];
            for (int i = 0; i < parameters.length; i++)
            {
                arguments[i] = argument(parameters[i]);
            }
            return type.cast(constructor.newInstance(arguments));
        }
        catch (InvocationTargetException error)
        {
            throw new IllegalStateException("Constructor failed: " + type.getName(), error.getCause());
        }
        catch (ReflectiveOperationException error)
        {
            throw new IllegalStateException("Cannot construct " + type.getName(), error);
        }
    }

    private void ensureOpen()
    {
        if (closed)
        {
            throw new IllegalStateException("Injector already closed");
        }
    }

    // Aliases and prebuilt values are borrowed. Only the creator registers disposal.
    private <T> T own(T instance)
    {
        if (!(instance instanceof OnDestroy || instance instanceof AutoCloseable))
        {
            return instance;
        }
        for (Injector scope = this; scope != null; scope = scope.parent)
        {
            if (scope.owned.contains(instance) || scope.services.values().stream().anyMatch(value -> value == instance))
            {
                return instance;
            }
        }
        owned.add(instance);
        lifetime.onDestroy(() -> dispose(instance));
        return instance;
    }

    private void dispose(Object instance)
    {
        try
        {
            if (instance instanceof OnDestroy hook)
            {
                hook.onDestroy();
            }
            else if (instance instanceof AutoCloseable resource)
            {
                resource.close();
            }
        }
        catch (Exception failure)
        {
            Class<?> source = instance.getClass().isAnnotationPresent(Component.class) ? instance.getClass() : owner;
            report(source, "onDestroy", failure);
        }
    }

    // A view owns its controller even if closed before the first DOM mount.
    void manageController(Object instance)
    {
        controller = instance;
    }

    public void releaseController(Object instance)
    {
        if (controller == instance)
        {
            controller = null;
        }
        dispose(instance);
    }

    public void report(Class<?> component, String operation, Throwable cause)
    {
        report(component, operation, cause, "");
    }

    public void report(Class<?> component, String operation, Throwable cause, String location)
    {
        if (parent != null)
        {
            parent.report(component, operation, cause, location);
            return;
        }
        var failure = new ErrorHandler.Failure(component, operation, cause, location);
        try
        {
            handler.handle(failure);
        }
        catch (RuntimeException secondary)
        {
            ErrorHandler.log(failure);
            secondary.printStackTrace();
        }
    }

    @Override
    public void close()
    {
        if (!closed)
        {
            closed = true;
            if (parent != null)
            {
                parent.children.remove(this);
            }
            while (!children.isEmpty())
            {
                children.getLast().close();
            }
            if (controller != null)
            {
                releaseController(controller);
            }
            lifetime.release(error -> report(owner, "cleanup", error));
            owned.clear();
            services.clear();
            providers.clear();
        }
    }
}
