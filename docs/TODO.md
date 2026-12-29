# Axiora framework assessment and development roadmap

## Bootstrap UI components

Track the [component inventory and phased implementation plan](BOOTSTRAP.md) as controls are added.

## v1.0.0 update

The local [release](RELEASE.md) includes MIT terms, versioned artifacts, [API documentation](API.md), sources and examples. Public upload is deferred. macOS ARM64 was tested locally. Windows and Linux remain pending in the [desktop matrix](../.github/workflows/release-check.yml).

## v0.9.0 update

The [release review](RELEASE.md) records compatibility and migration, JDK 21 and 25 desktop checks, measurements, the trusted-template boundary and bundled notices. Run `./gradle/gradlew releaseCheck` and `./scripts/verify-distribution.sh` before packaging. Platform coverage and final licensing remain v1.0.0 tasks.

## v0.8.0 update

[Module boundaries and distribution](README.md#distribution) cover five published libraries and a desktop demo. The [offline verification script](../scripts/verify-distribution.sh) builds an independent consumer from the archived Maven repository and launches both packaged applications. No application currently requires a second renderer.

## v0.7.0 update

[Component fixtures](README.md#component-fixtures) mount real JavaFX views with test-only root overrides. Run `./gradle/gradlew desktopCheck` to verify rendering, localization, offline assets, Bootstrap interactions, forms, keyed updates, and async navigation. [Template diagnostics](README.md#template-diagnostics) preserve fragment locations. The [component generator](README.md#generating-a-component) creates three sibling files. [Hot reload evaluation](README.md#developer-tooling-evaluation) recommends deferring live reload until component and service lifetimes can be preserved.

## v0.6.0 update

[Asynchronous operations](README.md#asynchronous-operations) include a JavaFX executor, interruptible virtual-thread work, and component-scoped tasks that reject stale results. The user detail page demonstrates loading, cancellation, retry, success, and missing-user failures. Run `./gradle/gradlew :samples:demo:asyncSmoke` for the desktop check. See [virtual thread trade-offs](README.md#virtual-threads) and [race condition tests](../libraries/core/src/test/java/io/axiora/async/AsyncTaskTest.java).

## v0.5.0 update

[Routing](README.md#routing) now supports route tables, links, programmatic navigation, parameters, per-view history, guards, and fallback pages. The demo keeps its header mounted across transitions. [Router tests](../libraries/core/src/test/java/io/axiora/core/RouterTest.java) cover cancellation, failed activation, history, and cleanup.

## v0.4.0 update

[Typed forms and validation](README.md#typed-forms-and-validation) support text, numbers, checkboxes, and single selects. The demo validates user names, translates errors, and resets after successful submission. Run `./gradle/gradlew :axiora-core:formsSmoke` on a graphical desktop for WebView integration checks.

## v0.3.0 update

[Keyed lists](README.md#keyed-list-updates) and [computed caching](README.md#computed-caching) are implemented. The demo tracks users by ID. Regression tests cover component reuse, duplicate keys, and dependency changes. Run `./gradle/gradlew :axiora-core:keyedFocusSmoke` on a graphical desktop to check focus and selection during a 1,000-row append.

## v0.2.0 update

Lifecycle hooks, injector-owned cleanup, and configurable error reporting are implemented. See the [lifecycle and cleanup guide](README.md#lifecycle-and-cleanup) and [regression tests](../libraries/core/src/test/java/io/axiora/core/LifecycleTest.java).

## Historical framework assessment — v0.1.0

**Axiora is ready for prototypes and small desktop applications.** It already provides a reusable component model, reactive state, and dependency injection. Before adopting it for a long-lived business application, prioritize predictable component cleanup, error reporting, and efficient list updates.

Developers can describe views in HTML and CSS and write application logic in Java. This lets them use Java types, services, concurrency tools, and existing libraries without writing JavaScript or TypeScript. Keep Angular conventions where they help desktop developers, and use real application requirements to guide further additions.

### Capability review

| Area | Current assessment | Remaining work |
| --- | --- | --- |
| Components and views | Java controllers, HTML templates, and scoped CSS are separated by component. | Document lifecycle guarantees. |
| Reactive state | Signals and effects track dependencies. Computed values recalculate on every read. | Cache derived values and test invalidation. |
| Structural directives | `*axIf` and `*axFor` work. List changes rebuild the entire region. | Preserve row identity during updates. |
| Component communication | `@Input`, `@Output`, and two-way bindings such as `[(count)]` are available. | Specify when input changes trigger hooks. |
| Forms | `[(axModel)]` supports text inputs bound to `Signal<String>`. | Add typed controls, validation, and field state. |
| Dependency injection | Interfaces, provider scopes and strategies, injection tokens, and lookup modifiers are supported. | Define service ownership and disposal. |
| Internationalization | The demo switches between English and Japanese. | Extend coverage to validation and error messages. |
| Bootstrap integration | CSS, JavaScript plugins, and icon fonts work offline in the demo. | Automate WebView interaction and rendering checks. |
| Lifecycle and errors | The view closes its binder. Public lifecycle hooks and centralized error handling are missing. | Cover teardown, partial initialization, and failures. |
| Navigation | No built-in router is available. | Add route handling and navigation history. |
| Asynchronous work | Applications must schedule UI updates on the JavaFX Application Thread. | Integrate completion, cancellation, and error handling. |
| Developer tools | A runnable demo, unit tests, and a smoke test are available. | Add component test helpers and template diagnostics. |

**Test snapshot at review time:** 45 JUnit tests passed, including 43 in `axiora-core` and 2 in `demo`. The separate `coreSmoke` check also passed. These results do not establish memory stability during prolonged use or compatibility across desktop platforms.

### Recommended implementation order

Start with lifecycle hooks, then centralized error handling, then keyed list updates. Row removal needs a reliable cleanup contract, and a failed hook must not prevent cleanup of other resources.

The examples below illustrate proposed APIs. They are design sketches, not runnable v0.1.0 examples.

#### 1. Component lifecycle and error handling

| Proposed hook | When it runs |
| --- | --- |
| `OnChanges` | When bound inputs change, including the initial assignment |
| `OnInit` | Once initial inputs are available |
| `AfterViewInit` | Once the component DOM has been built and bound |
| `OnDestroy` | Once when the component is removed or its owner closes |

```java
@Component(
    selector = "app-user-list",
    templateUrl = "user-list.html",
    styleUrl = "user-list.css"
)
public class UserList implements OnInit, OnDestroy
{
    @Override
    public void onInit()
    {
        loadUsers();
    }

    @Override
    public void onDestroy()
    {
        releaseResources();
    }
}
```

A shared error handler should preserve the original exception and identify the component, template, and operation that failed. Test cleanup after a partially completed initialization.

#### 2. Keyed list updates

In [DomBinder.bindFor()](../libraries/core/src/main/java/io/axiora/template/DomBinder.java), the current call to `region.clear()` removes all existing rows. Appending one user to a list of 1,000 recreates 1,001 rows. With stable keys, the renderer could insert one row while preserving focus and local state in the others.

```html
<tr *axFor="let user of users(); track user.id">
    <td>{{ user.name }}</td>
</tr>
```

#### 3. Forms and validation

```html
<input type="text" [(axModel)]="name" required>
<input type="number" [(axModel)]="age" min="0">
<input type="checkbox" [(axModel)]="enabled">

<select [(axModel)]="department">
    <option *axFor="let item of departments()" [value]="item.id">
        {{ item.name }}
    </option>
</select>
```

Define how blank and invalid values map to Java types. Support required fields, length and range limits, patterns, and custom validation. Expose `valid`, `invalid`, `dirty`, and `touched` so views can decide when to show translated feedback.

#### 4. Routing

A multi-screen application should be able to keep a shared navigation bar mounted while replacing the active view.

```html
<nav>
    <a routerLink="/dashboard">Dashboard</a>
    <a routerLink="/users">Users</a>
    <a routerLink="/settings">Settings</a>
</nav>
<router-outlet></router-outlet>
```

```java
@Routes(
{
    @Route(path = "/dashboard", component = Dashboard.class),
    @Route(path = "/users", component = UserList.class),
    @Route(path = "/settings", component = Settings.class)
})
public class AppRoutes
{
}
```

#### 5. Asynchronous operations

An executor backed by the JavaFX Application Thread would let services perform background work while UI updates stay on the correct thread.

```java
private final Signal<Boolean> loading = signal(false);

public void loadUsers()
{
    loading.set(true);
    userService.findAllAsync()
        .thenAcceptAsync(users::set, uiExecutor)
        .whenCompleteAsync((result, error) ->
        {
            loading.set(false);
            if (error != null)
            {
                errorHandler.handle(error);
            }
        }, uiExecutor);
}
```

This example assumes one active request. The framework should also handle cancellation, overlapping requests, and completion after component destruction.

### Proposed module structure

See the [current module boundaries](README.md#3-project-structure). Extract additional modules when they can be tested, used, or distributed independently.

```text
axiora/
├── libraries/
│   ├── core/
│   ├── forms/
│   ├── javafx/
│   ├── reactive/
│   ├── template/
│   ├── router/
│   ├── i18n/
│   ├── testing/
│   └── bootstrap/
├── axiora-cli/
├── samples/
│   ├── counter/
│   ├── demo/
│   ├── playground/
│   ├── todo/
│   └── user-management/
└── docs/
```

## Development roadmap

The following milestones are proposed priorities. Checked items describe completed work through the local v1.0.0 release.

### v0.1.0 — Current capabilities

- [x] Separate the framework core from the runnable JavaFX demo.
- [x] Support Java controllers, HTML templates, and scoped CSS per component.
- [x] Provide Signal, Computed, Effect, event binding, `*axIf`, and `*axFor`.
- [x] Support `@Input`, `@Output`, two-way component binding, and `[(axModel)]` for text inputs backed by `Signal<String>`.
- [x] Support injectable services, interface bindings, component providers, injection tokens, and dependency lookup modifiers.
- [x] Provide English and Japanese translations in the demo.
- [x] Bundle Bootstrap CSS, JavaScript plugins, and Bootstrap Icons for offline use.

### v0.2.0 — Component lifecycle and error handling

- [x] Define the invocation order of `OnChanges`, `OnInit`, `AfterViewInit`, and `OnDestroy`. Document when initial inputs and DOM nodes become available.
- [x] Invoke destruction hooks exactly once when a conditional view disappears, a list row is removed, or the root view closes.
- [x] Release effects, listeners, subscriptions, and component-owned resources on teardown. Keep shared services alive until their owner closes.
- [x] Add a configurable error handler for template, binding, event, and lifecycle failures. Preserve the original exception and identify the affected component.
- [x] Test repeated mounting, failed initialization, and teardown after errors. Verify that removed components receive no further updates.

### v0.3.0 — Rendering and reactive performance

- [x] Add keyed updates to `bindFor()` with syntax such as `*axFor="let user of users(); track user.id"`. Preserve existing unkeyed behavior.
- [x] Reuse DOM nodes and component instances across inserts, removals, and reordering. Refresh row values and `$index`, and report duplicate keys.
- [x] Test a 1,000-row list. Adding one row should create only one new row and preserve focus in an existing input.
- [x] Cache computed values until a dependency changes. Test repeated reads, nested computations, and conditional dependencies.

### v0.4.0 — Forms and validation

- [x] Extend `[(axModel)]` to numbers, checkboxes, and select controls. Define conversion rules for empty and invalid values.
- [x] Add required, length, range, pattern, and custom validators.
- [x] Expose valid, invalid, dirty, and touched states. Demonstrate localized validation messages and submission handling.

### v0.5.0 — Routing

- [x] Define a route table and support `routerLink`, `<router-outlet>`, and programmatic navigation.
- [x] Add route parameters, navigation history, guards, and a fallback for unknown routes.
- [x] Test that cancelled navigation preserves the current view and successful navigation releases the previous view.

### v0.6.0 — Asynchronous operations

- [x] Provide a JavaFX UI executor for signal updates from `CompletableFuture` and background tasks.
- [x] Demonstrate loading, success, failure, and cancellation with a user service. Evaluate virtual threads for blocking operations.
- [x] Prevent late results from updating destroyed components or overwriting newer results.

### v0.7.0 — Testing and developer tools

- [x] Provide test helpers for mounting components, overriding providers, triggering events, and asserting DOM updates.
- [x] Automate JavaFX rendering checks for locale changes, offline assets, and Bootstrap interactions.
- [x] Improve template diagnostics with resource paths and source locations. Evaluate hot reload and a component generator.

### v0.8.0 — Modules and distribution

- [x] Separate JavaFX rendering concerns from reusable framework logic. Evaluate another renderer only if an application needs one.
- [x] Review module boundaries for reactivity, templates, forms, routing, localization, testing, and Bootstrap integration. Split modules when independent use justifies it.
- [x] Publish a consumable library artifact and verify it from a separate sample project. Test packaged applications offline.

### v0.9.0 — Release preparation

- [x] Review public APIs, compatibility guarantees, migration guidance, and supported Java and JavaFX versions. Evaluate Java 25 support.
- [x] Measure startup time, list updates, and memory use across repeated navigation and view destruction.
- [x] Document the trusted-template boundary and review bundled dependencies and licenses.
- [x] Exercise the framework in a multi-screen user management sample and resolve release blockers.

### v1.0.0 — Stable release

- [x] Finalize the project license.
- [ ] Review the Axiora name for potential conflicts before external publication.
- [ ] Verify installation, build, tests, and packaging on each supported platform.
- [x] Publish versioned artifacts, API documentation, examples, and release notes locally.
