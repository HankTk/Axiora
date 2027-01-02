# Axiora 1.0.0

English | [日本語](README.ja.md)

Axiora is a Java desktop UI framework inspired by Angular. Write components in Java, describe their views in HTML and CSS, and run them in a JavaFX WebView.

![Axiora component playground with sidebar navigation, a counter, and a user list](images/axiora-playground.png)

## Template directives

Use `*axIf` for conditional rendering, `*axFor` for lists and `*axModel` for two-way form binding. The equivalent `[(axModel)]` form is also supported. Component bindings such as `[(count)]` keep their property names.

```html
<input *axModel="name">
<ul *axIf="!users().isEmpty()">
    <li *axFor="let user of users(); track user.id">{{ user.name }}</li>
</ul>
```

## Quick start

Open a terminal in the workspace root, the directory containing `gradle/`, `libraries/` and `samples/`. If you are reading this file from inside `docs/`, run `cd ..` first. Use JDK 21 and a graphical desktop. Choose one command and close the application window to return to your terminal.

### macOS and Linux

**Demo** opens the component playground with a counter, user management, navigation and language switching.

```sh
./gradle/gradlew :samples:demo:run
```

**Counter** opens a single component. Click **Increment** to update the displayed value. Its [Java controller, HTML and CSS](../samples/counter/src/main/java/sample/counter/) are in the same directory.

```sh
./gradle/gradlew :samples:counter:run
```

### Windows PowerShell

```powershell
# Demo
.\gradle\gradlew.bat :samples:demo:run

# Counter
.\gradle\gradlew.bat :samples:counter:run
```

Both applications use the workspace libraries directly. Gradle builds dependencies automatically. No local Maven publication is required. For the separately packaged counter, see [Distribution](#distribution).

## 1. Requirements

- JDK 21 is the recommended runtime and compilation target. JDK 25 was also tested on macOS Apple Silicon. Use an ARM64 JDK on Apple Silicon.
- The included wrapper runs Gradle 9.8.0 and resolves JavaFX 21.0.8. The first build needs internet access for Gradle, plugins and libraries.
- Use a graphical desktop. See the [release review](RELEASE.md) for platform verification, Java 25 warnings and bundled licenses.

### Workspace JDK on macOS

This workspace keeps JDK 21 in `.jdks/jdk21/`. Its Java home is `$PWD/.jdks/jdk21/Contents/Home` when you are in the workspace root. Press **Command + Shift + .** in Finder to show hidden folders such as `.jdks/`.

The [Gradle wrapper](../gradle/gradlew) automatically uses this JDK when `JAVA_HOME` is unset, selects a JDK older than 21, or points to the former `build/jdk21/Contents/Home` location. An explicitly selected JDK 21 or newer takes precedence. Git ignores `.jdks/`, so a fresh clone needs a separate JDK installation.

### macOS setup with Homebrew

If you need a JDK, install it and select it in your current shell.

```sh
brew install openjdk@21
export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

### Startup checks

Run `java -version` and `./gradle/gradlew --version` to check the JDK selected by your shell and Gradle. The versions can differ when the wrapper selects the workspace JDK. To use it in the current shell too, run the following from the workspace root.

```sh
export JAVA_HOME="$PWD/.jdks/jdk21/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

| Symptom | What to check |
| --- | --- |
| Wrapper not found | Run commands from the workspace root. Look for `gradle/gradlew`. |
| Permission denied on macOS or Linux | Restore the executable bit with `chmod +x gradle/gradlew`. |
| Sample task not found | Run `./gradle/gradlew projects` and look for `:samples:demo` and `:samples:counter`. With a system Gradle installation, use `gradle -p gradle projects`. |
| Desktop window cannot open | Run in a graphical session. For headless checks, see [Testing](#7-testing). |

## 2. If either the workspace root or `gradle/` is already linked, select **Reload All Gradle Projects**. For a new link, choose `gradle/build.gradle` and the included Wrapper. Only one link is needed.

1. Open the workspace directory so both `libraries/` and `samples/` are visible.
2. In the Gradle tool window, link `gradle/build.gradle` and select the included Wrapper. If the workspace root is already linked, unlink it first. If `gradle/` is already linked, use **Reload All Gradle Projects**.
3. Set the Project SDK and Gradle JVM to JDK 21 and sync the project.
4. In the Gradle tool window, expand **samples**, choose **demo** or **counter**, then run **Tasks → application → run**.

You can also run the [quick start](#quick-start) commands in the IDE terminal. The Gradle tasks configure the JavaFX module path and launch options.

## 3. Project structure

The [workspace settings](../gradle/settings.gradle) map short source directory names to Gradle projects. For example, `./gradle/gradlew :axiora-core:test` tests `libraries/core/`.

```text
Axiora/
├── .jdks/                 Local JDKs, ignored by Git and preserved by clean
│   └── jdk21/Contents/Home/
├── build/                 Generated outputs removed by clean
│   ├── apps/              macOS bundles generated by buildApp
│   │   ├── Axiora Counter.app
│   │   └── Axiora Demo.app
│   ├── libraries/
│   └── samples/
├── docs/                  README, API guide, release notes and roadmap
├── settings.gradle
├── gradle/
│   ├── settings.gradle
│   ├── build.gradle
│   ├── gradlew
│   ├── gradlew.bat
│   ├── generate-component.gradle
│   ├── javafx-distribution.gradle
│   └── gradle/wrapper/
├── libraries/
│   ├── core/
│   ├── forms/
│   ├── javafx/
│   ├── reactive/
│   └── ui/
├── licenses/              Third-party notices
├── samples/
│   ├── counter/
│   └── demo/
├── scripts/               Distribution verification
└── LICENSE
```

| Gradle project | Responsibility | Direct Axiora dependencies |
| --- | --- | --- |
| `axiora-reactive` | Signals, computed values and subscriptions | None |
| `axiora-forms` | Form state and validation | reactive |
| `axiora-core` | Components, DI, lifecycle, templates, W3C DOM bindings, routing, localization and asynchronous tasks | reactive, forms |
| `axiora-javafx` | WebView rendering, WebKit input validity, UI dispatch and optional test fixtures | core |
| `axiora-ui` | 35 controls including inputs, date picker, dialog, tabs, tree, chart, table and editable grid | core |
| `samples:demo` | Desktop application, translations, Bootstrap and Bootstrap Icons | javafx, ui |
| `samples:counter` | Counter example with a standalone build | javafx |

The first three libraries run without JavaFX. Templates, routing and localization share component scopes and binding lifetimes in core. Bootstrap stays with the application so consumers can choose their own styles. JavaFX is the only renderer currently needed. These are Gradle libraries with existing Java package names preserved. Keep Axiora on the classpath because some packages span JARs. The desktop launchers put OpenJFX on the module path.

### Build outputs

Run `./gradle/gradlew build` to compile, test and package the workspace. All module outputs are collected under the top-level `build/` directory.

| Output | Location |
| --- | --- |
| Library JARs | `build/libraries/<module>/libs/` |
| macOS applications (`buildApp`) | `build/apps/` |
| Workspace applications | `build/samples/counter/` and `build/samples/demo/` |
| Module test results | `reports/tests/test/index.html` under each tested module's output directory |
| Independent counter built from the checkout | `build/standalone/counter/` |
| Local Maven repository | `build/repository/1.0.0/` |
| Release archives | `build/distributions/` |

The extracted counter ZIP uses its own `build/` directory. See the [API guide](API.md) for an example using the extracted repository.

### Distribution

#### macOS applications

Use a full JDK 21 with `jpackage`. From the workspace root, run the following command to delete all generated files under `build/` and rebuild both applications. The [workspace JDK](#workspace-jdk-on-macos) stays in `.jdks/`.

```sh
./gradle/gradlew clean buildApp
```

To keep existing build outputs, omit `clean`.

| Application | Command |
| --- | --- |
| Both | `./gradle/gradlew buildApp` |
| Demo only | `./gradle/gradlew :samples:demo:buildApp` |
| Counter only | `./gradle/gradlew :samples:counter:buildApp` |

In Finder, open `build/apps/` and double-click **Axiora Demo.app** or **Axiora Counter.app**. Each bundle includes Java and JavaFX for the build Mac's architecture, so users can launch it without installing Java or Gradle. These local builds have no Developer ID signature or Apple notarization.

#### Release archives

Run `./gradle/gradlew releaseZip` to create the complete platform bundle under `build/distributions`. See the [API guide](API.md) in the extracted bundle for offline documentation and examples.

Run from the project root with the wrapper.

```sh
./gradle/gradlew repositoryZip counterZip :samples:demo:distZip
./gradle/gradlew -p samples/counter run
```

The first command publishes five libraries with sources and metadata into `build/repository/1.0.0` locally. No upload is involved. The independent [counter build](../samples/counter/build.gradle) resolves `io.axiora:axiora-javafx:1.0.0` and its transitive dependencies from that Maven repository. Applications supply OpenJFX 21.0.8 with the controls and web modules for their target platform. For graphical tests add `testImplementation testFixtures('io.axiora:axiora-javafx:1.0.0')`.

- Extract `build/distributions/axiora-1.0.0-repository.zip` into a repository directory.
- Extract `build/distributions/axiora-1.0.0-counter.zip` separately. In that directory run `./gradlew -PaxioraRepository=/absolute/path/to/repository run`. The archive includes the wrapper and launcher configuration.
- Extract `build/samples/demo/distributions/demo-1.0.0.zip` and run `demo-1.0.0/bin/demo` or `demo-1.0.0/bin/demo.bat`. The archive contains platform-specific JavaFX libraries and local assets. Build on the target OS and architecture. Install a matching JDK 21 or 25 separately. Launching the packaged application requires neither Gradle nor network access.

On macOS, Linux or Windows with Git Bash and a graphical session, set `JAVA_HOME` to a compatible JDK and run `./scripts/verify-distribution.sh` after caching Gradle, plugins and dependencies. It uses Gradle offline, builds from the two extracted archives and runs both packaged launchers with `--smoke-test`.

### Generating a component

Use PascalCase for the Java class and filename, without a `Component` suffix. Use kebab-case for the matching HTML and CSS files. Run the Gradle task from the project root.

```bash
./gradle/gradlew :samples:demo:generateComponent -Pcomponent=features/orders/order-detail
```

This creates `OrderDetail.java`, `order-detail.html`, and `order-detail.css` in `samples/demo/src/main/java/example/axiora/app/features/orders/orderdetail`. The selector is `app-order-detail`. Use lowercase package segments and a lowercase, hyphen-separated final name. The task rejects invalid Java packages, parent traversal, and existing target files. Register the result in the parent component's imports or in the route table.

### Adding a feature

1. Create a package under `example.axiora.app.features`, such as `orders`. Keep its controller, template, and stylesheet together. If the feature has multiple views, use subpackages such as `orders.list` and `orders.detail`. Keep models used by both views in `orders`.
2. Set `templateUrl` and `styleUrl` to filenames relative to the controller. The demo's Gradle `processResources` task copies HTML and CSS from the Java source tree into the matching packages. No per-feature build configuration is required.
3. Register the component in its parent's `imports` and add its selector to the parent template. Place persistent layout components such as the header under `app.layout`.
4. Put application-wide assets in `samples/demo/src/main/resources`. The leading slash in `/styles.css` resolves the stylesheet from the classpath root. Mirror Java packages under `samples/demo/src/test/java` when adding tests.

## 4. Components

### Reusable UI controls

See [Bootstrap 5.3 coverage and planned components](BOOTSTRAP.md) for examples. Alerts, badges, close buttons, progress bars and spinners work without Bootstrap JavaScript. Load Bootstrap CSS in the app for contextual colors.

Place markup inside `ax-card`, `ax-list-group` and `ax-button-group` to retain the parent’s variables and handlers. See the user list and language switcher in the demo. User details show `ax-placeholder` while loading.

The demo navbar (`ax-navbar`) collapses at 640 CSS pixels or less. The user list uses `ax-pagination` with five users per page. Add three users to the initial list to reach page two. The `ax-breadcrumb` links on the detail screen lead back to the list and playground.

In **UI controls → Combined examples → Task settings**, choose the priority in `ax-dropdown`, edit the draft in `ax-collapse` and read the priority guide in `ax-accordion`. The Tasks tab shares the draft and priority. Register the [component scripts](BOOTSTRAP.md#disclosure-and-selection) in the root’s `globalScriptUrls` for arrow keys, Escape and focus handling.

The counter buttons use `ax-tooltip`. In **UI controls → Combined examples → Tasks**, open **Task help** for an `ax-popover` or add a task to see an `ax-toast`. The default five-second timeout restarts when the pointer and focus leave the notification. See [scripts and examples](BOOTSTRAP.md#tooltips-popovers-and-toasts).

In **UI controls → Combined examples → Quick guide**, choose a topic in `ax-carousel` with the controls or the Left and Right keys. **Read instructions** opens `ax-offcanvas` at that topic. Scrolling the guide updates `ax-scrollspy` and the selected slide. Escape closes the drawer and restores focus to the opener. See [scripts and examples](BOOTSTRAP.md#offcanvas-carousel-and-scrollspy).

Open **UI controls** (`/ui`) and choose a component from the list. The initial AxButton sample (`/ui/button`) shows variants, outlines and button states. Use **Combined examples** (`/ui/examples`) to add tasks and filter by priority. Leaving the page clears the list.

Add `implementation project(':axiora-ui')` to the JavaFX app's Gradle dependencies. In a separate project, configure the Maven repository produced by `./gradle/gradlew repositoryZip` and add `implementation 'io.axiora:axiora-ui:1.0.0'`. The JAR includes scoped CSS. Bootstrap is optional.

Keep Java, HTML and CSS in a folder named after the class. For example, `libraries/ui/src/main/java/io/axiora/ui/AxDataGrid/` contains `AxDataGrid.java`, `ax-data-grid.html` and `ax-data-grid.css`.

Import controls from their individual packages (e.g. `import io.axiora.ui.AxDataGrid.AxDataGrid;`) and register them in the parent's `@Component` imports. This example simplifies [CombinedExample.java](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/CombinedExample.java) and [combined-example.html](../samples/demo/src/main/java/example/axiora/app/pages/controls/CombinedExample/combined-example.html).

```java
@Component(
    selector = "app-controls",
    templateUrl = "controls.html",
    imports = { AxButton.class, AxCheckbox.class, AxTextField.class, AxSelect.class, AxTable.class }
)
```

```html
<ax-text-field label="Task" [(value)]="draft"></ax-text-field>
<ax-select label="Priority" [options]="priorities" [(value)]="priority"></ax-select>
<ax-button label="Add" [disabled]="blank()" (action)="add()"></ax-button>
<ax-checkbox label="P1 only" [(checked)]="urgentOnly"></ax-checkbox>
<ax-table caption="Tasks" [columns]="columns()" [rows]="rows()" emptyText="No tasks"></ax-table>
```

Bind inputs to writable signals. Buttons and inputs accept `[disabled]`. Supply `List<String>` for `options` and `columns`, and `List<List<String>>` in column order for `rows`. Each option uses the same string for its label and value. The table is read-only. Replace lists to update them. Set the CSS variable `--ax-accent` to customize the accent color.

#### Selection, dates, dialogs, navigation and editing

Try **Inputs and dates** and **Tree and grid** in Demo. Register the required classes in the parent's `imports`.

```html
<ax-tabs [items]="tabs()" [(selected)]="tab"></ax-tabs>
<div [hidden]="tab() != 0">…</div>
<div [hidden]="tab() != 1">
    <ax-radio-button label="Priority" [options]="priorities" [(value)]="level"></ax-radio-button>
    <ax-date-picker label="Due" [(value)]="due"></ax-date-picker>
</div>
<div [hidden]="tab() != 2">
    <ax-tree-view [nodes]="files" [(selected)]="file"></ax-tree-view>
    <ax-data-grid [columns]="gridColumns()" [(rows)]="cities"></ax-data-grid>
    <ax-button label="Reset" (action)="askReset()"></ax-button>
</div>
<ax-dialog title="Reset" message="Discard changes?" [(open)]="confirming" (result)="reset($event)"></ax-dialog>
```

- `AxRadioButton` isolates each group by name. Supply a list of unique strings.
- `AxDatePicker` uses an ISO date string such as `2026-12-29` or an empty string. Pass seven Monday-first labels to `[weekdays]`.
- `AxTabs` emits a zero-based index. Use `[linked]="true"` with one panel per item. See [Bootstrap setup for AxButton, AxNav, AxTabs and AxModal](BOOTSTRAP.md#bootstrap-53-runtime).
- `AxTreeView` accepts a `List<AxTreeView.Node>`. Each node takes a unique ID, a label and an optional list of children. Selection returns the ID.
- `AxDialog` emits true on confirmation and false on cancellation. Add `"/io/axiora/ui/AxDialog/ax-dialog.js"` to the root's `globalScriptUrls` for focus management and Escape handling.
- `AxChart` Bind a `List<AxChart.Item>` to `<ax-chart label="Users" [items]="cities()"></ax-chart>`. Each item pairs a label with a signed integer. Set `type` to `horizontal` (default), `vertical`, `line` or `pie`. Bind `[type]="type()"` to switch at runtime. Pie charts show `emptyText` for negative values or a zero total. Set `emptyText` for an empty list. See the [interactive example](../samples/demo/src/main/java/example/axiora/app/pages/controls/ChartExample/ChartExample.java).
  For grouped horizontal or vertical bars and multi-series lines, bind `[series]="trends()"` to a `List<AxChart.Series>`. Each series takes a name and a list of items with the same ordered labels. Bars are grouped by category. All series share one scale and keep their colors across chart types. With no series, the chart uses `items`.
- `AxDataGrid` toggles ascending and descending case-insensitive text order on header clicks. Supply one string per column in each row. Click a cell to edit. Saving emits a new list in source order through `rowsChange`. Cancellation leaves the data unchanged. Replacing the rows from the parent discards pending edits. Use `[editable]="false"` to disable editing. The application handles persistence.

### Lifecycle and cleanup

Implement any of the following interfaces from `io.axiora.core`. The hooks run synchronously on the JavaFX Application Thread when using `AxioraView`.

| Hook | Timing |
| --- | --- |
| `OnChanges.onChanges()` | Once after all initial bound inputs are assigned, even when a value equals its default. No call for components without bound inputs. Later changes run once per changed binding. |
| `OnInit.onInit()` | Once after initial inputs and before binding the component's own template. |
| `AfterViewInit.afterViewInit()` | Once after binding the DOM and initializing child views, before any guarantee of a screen repaint. |
| `OnDestroy.onDestroy()` | Once on removal, view closure, or rollback of a constructed component. Children are destroyed before their parent. |

The initial order is parent initialization, child initialization, child view readiness, then parent view readiness. Input updates do not repeat initialization. Removing a `*axIf` branch destroys its instances. A keyed `*axFor` destroys only removed rows. An unkeyed loop rebuilds its rows on each list update. Restoring the branch creates new ones.

Axiora removes template listeners, output subscriptions, and binding effects automatically. Inject `DestroyRef` to register cleanup for resources created by application code. Register each resource as soon as it is acquired so cleanup also runs after a later initialization failure.

```java
@Component(selector = "app-status", templateUrl = "status.html")
public class Status implements OnInit
{
    @Input
    public final Signal<String> status = signal("");

    private final DestroyRef lifetime;

    public Status(DestroyRef lifetime)
    {
        this.lifetime = lifetime;
    }

    @Override
    public void onInit()
    {
        var effect = Effect.create(() -> System.out.println(status.get()));
        lifetime.onDestroy(effect::close);
    }
}
```

Callbacks run in reverse registration order. Injector-created providers are released in their owning scope using `OnDestroy` or, as a fallback, `AutoCloseable`. Aliases do not acquire ownership. Prebuilt values supplied by the caller remain caller-owned. A root service survives removal of a child. Close the view in `Application.stop()`. When using `DomBinder` directly, close the binder before closing an externally supplied injector.

### Error handling

Supply an `ErrorHandler` through the root provider configuration or the view's prebuilt values. Without a custom handler, Axiora logs failures to standard error.

```java
ErrorHandler handler = failure ->
{
    System.err.println(failure.component().getName() + " " + failure.location()
            + " " + failure.operation());
    failure.cause().printStackTrace();
};
var view = new AxioraView(App.class, Map.of(ErrorHandler.class, handler));
```

Template loading and synchronous construction failures are reported and rethrown. Initial DOM binding failures release the partial tree and display an error in the WebView. Later binding and event failures are reported without closing the entire view. A failed structural mount removes its partial DOM. Cleanup continues after an individual callback throws a runtime exception.

### Template diagnostics

`ErrorHandler.Failure.location()` reports the classpath resource and the one-based line and column of the owning opening tag for DOM bindings and events. For example, `/io/axiora/core/diagnostics/fragment.html:4:3` points to the original fragment before inclusion. The loader records positions in `data-ax-source` so repeated and conditional nodes keep their coordinates. Expression parser offsets are relative to the expression. `failure.template()` still returns the component's declared template. When no element is available, the location falls back to its resource path. Include errors also identify the calling directive in the exception message.

### Asynchronous operations

Use the types in `io.axiora.async` to keep blocking work off the JavaFX Application Thread. Inject `UiExecutor` into a component to schedule a callback with `ui.execute(...)` or to supply an explicit executor to `thenAcceptAsync` and `whenCompleteAsync`. It always queues work through `Platform.runLater`. A plain callback has no information about the lifetime of its component.

For a page that can be closed or refreshed, create **one** `AsyncTask<T>` per independent operation. Inject the page's `DestroyRef` and reuse the same task for retries. The [user detail page](../samples/demo/src/main/java/example/axiora/app/features/users/detail/UserDetail.java) follows this pattern.

```java
public final AsyncTask<User> lookup;
private final UserDirectory directory;
private final String id;

public UserDetail(ActivatedRoute route, UserDirectory directory, UiExecutor ui, DestroyRef lifetime)
{
    this.directory = directory;
    id = route.param("id");
    lookup = new AsyncTask<>(ui, lifetime);
}

public void reload()
{
    lookup.start(() -> directory.findByIdAsync(id));
}

public void cancel()
{
    lookup.cancel();
}
```

```html
<p *axIf="lookup.loading">{{ i18n('users.loading') }}</p>
<h2 *axIf="lookup.succeeded">{{ lookup.value.name }}</h2>
<p *axIf="lookup.failed">{{ i18n('users.loadError') }}</p>
<p *axIf="lookup.cancelled">{{ i18n('users.cancelled') }}</p>
<button *axIf="lookup.loading" (click)="cancel()">{{ i18n('users.cancel') }}</button>
<button *axIf="!lookup.loading" (click)="reload()">{{ i18n('users.reload') }}</button>
```

- Call `start`, `cancel`, and `close` on the UI thread. The supplier runs there and must return a fresh future promptly. The task owns that future and may cancel it.
- `status.get()` progresses from `IDLE` to `LOADING`, then to `SUCCESS`, `FAILED`, or `CANCELLED`. Starting clears prior data and errors. Read the result via `value.get()` or the unwrapped failure via `error.get()`. Cancellation is distinct from failure.
- Each start invalidates the preceding request. The completion checks its generation on the UI thread so even queued or cancellation-resistant results cannot overwrite newer data. Destruction invalidates outstanding work without publishing another state. Closing is idempotent.
- [UserService](../samples/demo/src/main/java/example/axiora/app/features/users/UserService.java) captures an immutable snapshot on the UI thread. The worker searches that snapshot after a simulated 750 ms storage delay. No network access is required.

#### Virtual threads

`Background.submit(Callable<T>)` uses one Java 21 virtual thread per blocking operation and returns a `CompletableFuture<T>`. Cancelling the returned future requests interruption. The integration tests check virtual-thread execution, interruption during a blocking wait, and delivery to JavaFX. Use this for interruptible reads. Prefer existing asynchronous APIs when available. Bound concurrency separately for CPU-intensive work or scarce resources such as database connections. Code that ignores interruption can continue running, so avoid changing UI state inside the worker.

### Routing

[AppRoutes.java](../samples/demo/src/main/java/example/axiora/app/AppRoutes.java) defines the demo's route table. Register the table on the root component with `@Component(routes = AppRoutes.class, ...)`. Import routing types from `io.axiora.router`. Route components are compiled with their own styles and imports. Only the active page is instantiated.

```java
@Routes(
{
    @Route(path = "/", component = Playground.class),
    @Route(path = "/users", component = UserList.class),
    @Route(path = "/users/:id", component = UserDetail.class),
    @Route(path = "**", component = NotFound.class)
})
public class AppRoutes
{
}
```

Place one `<router-outlet>` in the root template. Keep persistent controls such as the header and navigation outside it.

```html
<app-header></app-header>
<nav>
    <a routerLink="/">Playground</a>
    <a routerLink="/users">Users</a>
</nav>
<router-outlet></router-outlet>
```

- The initial path defaults to `/`. Set `@Routes(initial = "/users", value = { ... })` to change it. The first matching route wins. Put specific paths before parameterized ones. The optional `**` fallback handles unmatched paths and preserves the requested path.
- Use `routerLink="/users/{{ user.id }}"` for interpolation or `[routerLink]="target()"` for an expression. Matching links receive `aria-current="page"` and the `router-link-active` class.
- Inject `ActivatedRoute` into a routed page or one of its children. Read `route.param("id")` for a decoded path segment, `route.params()` for the immutable parameter map, or `route.path()` for the requested application path. See [UserDetail.java](../samples/demo/src/main/java/example/axiora/app/features/users/detail/UserDetail.java).
- Inject `Router` to call `router.navigate("/users/42")`, `router.back()`, or `router.forward()` once the outlet is mounted. These methods return a success flag. The reactive fields `current`, `path`, `canGoBack`, and `canGoForward` are available to templates. From Java, read them with `.get()`.
- History is local to the view. Back and forward recreate the destination component. Store data that must survive navigation in a shared service. A successful new navigation drops forward entries. Selecting the current path keeps the same instance.
- v1.0.0 supports one root outlet, synchronous guards, and absolute application paths without query strings or fragments. Navigation stays inside the WebView and does not load external pages.

#### Navigation guards

Implement `CanDeactivate` on a page to veto leaving it, for example while a draft is dirty. Return `false` from `canDeactivate(ActivatedRoute destination)` to keep the page mounted. For incoming navigation, set `guard = UserGuard.class` on the destination's `@Route`. The guard is resolved through dependency injection.

```java
@Injectable
public class UserGuard implements RouteGuard
{
    @Override
    public boolean canActivate(ActivatedRoute destination)
    {
        String id = destination.param("id");
        return id != null && id.matches("[0-9]+");
    }
}
```

The outgoing guard runs first, followed by the incoming guard. Both apply to links, programmatic navigation, and history traversal. Cancellation preserves the active DOM, component, and history. If a destination fails to initialize, Axiora reports the error and disposes the candidate. Successful transitions release the previous page's subscriptions and local providers. See [RouterTest.java](../libraries/core/src/test/java/io/axiora/core/RouterTest.java).

### Passing data between components

The [playground page](../samples/demo/src/main/java/example/axiora/app/pages/playground/Playground.java) shares the count through a view service so that it survives navigation. The child receives the current value through `[count]` and emits proposed changes through `(countChange)`. The following simplified parent uses a local signal.

```java
@Component(
    selector = "app-playground",
    templateUrl = "playground.html",
    styleUrl = "playground.css",
    imports =
    {
        Counter.class,
        UserList.class
    }
)
public class Playground
{
    public final Signal<Integer> count = signal(0);
}
```

In the parent template, use each registered child's `selector` as the tag name. Write both the opening and closing tags and leave the element empty.

```html
<div class="workspace row g-4 align-items-start">
    <app-counter class="col-12 col-lg-5" [(count)]="count"></app-counter>
    <app-user-list class="col-12 col-lg-7"></app-user-list>
</div>
```

Each child must be a public concrete class with one public constructor. The constructor can take injectable services or no arguments. Axiora resolves HTML and CSS paths relative to the component class. Each occurrence of a child creates a separate instance. Expressions and event handlers in its template refer to that instance's fields and methods. Component styles are scoped to the component's template by default.

```java
@Component(
    selector = "app-counter",
    imports = io.axiora.ui.AxButton.AxButton.class,
    templateUrl = "counter.html",
    styleUrl = "counter.css"
)
public class Counter
{
    @Input
    public final Signal<Integer> count = signal(0);

    @Output
    public final EventEmitter<Integer> countChange = new EventEmitter<>();

    public final Computed<Integer> doubleCount = computed(() -> count.get() * 2);

    public void increment()
    {
        countChange.emit(count.get() + 1);
    }

    public void decrement()
    {
        countChange.emit(count.get() - 1);
    }

    public void reset()
    {
        countChange.emit(0);
    }
}
```

The counter template displays both values and binds the button to the Java method.

```html
<p>Count: {{ count() }}</p>
<p>Double: {{ doubleCount() }}</p>
<ax-button label="Increment" (action)="increment()"></ax-button>
<p *axIf="count() > 10">Count is greater than 10.</p>
```

#### Two-way component binding

`[(count)]="count"` passes the parent signal's current value to the child's `@Input` named `count`. When the child emits `countChange`, Axiora writes the payload to the parent signal. The updated value flows back to the child and refreshes the display.

For any `[(name)]="target"`, the child must expose an input named `name` and an output named `nameChange`. Aliases count as exposed names. The target must be a public, writable signal field on the parent. Use the field name without parentheses. For example, `[(count)]="total"` binds to the parent's `total` signal. Computed values, loop locals, and expressions such as `count()` cannot receive writes.

For custom validation or transformations, use the explicit form instead.

```html
<app-counter [count]="count()" (countChange)="onCountChange($event)"></app-counter>
```

The following parent handler gives the same behavior as the shorthand.

```java
public void onCountChange(int value)
{
    count.set(value);
}
```

#### Binding rules

- Import `Input`, `Output`, and `EventEmitter` from `io.axiora.core`. Declare each binding as a public instance field. Initialize it once and keep the reference final.
- Use `@Input` on a `Signal<T>`. A bracketed input evaluates an expression in the parent context and tracks changes to its signals. For string inputs, you can also use a literal such as `label="Count"` or interpolation such as `label="Row {{ $index }}"`. Unbound inputs retain their initial values. Changing a child signal alone does not update the parent.
- Use `@Output` on an `EventEmitter<T>`. Call `emit(value)` on the JavaFX Application Thread. The registered parent handler runs synchronously. It can use `$event` and local variables such as `$index` inside a loop.
- Field names are the default binding names. Use `@Input("initialValue")` or `@Output("selected")` to expose an alias. HTML binding names are case-insensitive. Java expressions and handler names are case-sensitive.
- Axiora removes input and output subscriptions when the instance leaves the DOM through `*axIf` or `*axFor`, or when the view closes.

### Services and dependency injection

Pass the root class to Axiora to enable constructor injection for the entire component tree.

```java
axiora = new AxioraView(App.class);
```

Each view has an independent root injector. Axiora creates services lazily and resolves their constructor parameters recursively. A concrete service must be a public class with `@Injectable` and one public constructor. Concrete services without an explicit provider are shared across the view. If you pass a prebuilt root object, you are responsible for constructing that object and its dependencies.

#### Injecting multiple values of the same type

Use a separate Java interface for each key. The interface extends `io.axiora.core.InjectionToken<T>` directly, where `T` is the value type. The interface's class literal identifies the binding. The demo's [Header.java](../samples/demo/src/main/java/example/axiora/app/layout/header/Header.java) declares two string keys.

```java
public interface AppName extends InjectionToken<String>
{
}

public interface Subtitle extends InjectionToken<String>
{
}
```

Register each key in the component's `providers` array. For nested interfaces, qualify the keys with the enclosing class name in the annotation.

```java
providers =
{
    @Provider(provide = Header.AppName.class, useValue = "Axiora"),
    @Provider(provide = Header.Subtitle.class, useValue = "header.subtitle")
}
```

Use `io.axiora.core.Inject` on a constructor parameter to select the key. Parameter names do not affect resolution.

```java
public Header(
        @Self @Inject(AppName.class) String name,
        @Self @Inject(Subtitle.class) String subtitle,
        I18n messages)
{
    this.messages = messages;
    japanese = computed(() -> messages.getLocale().getLanguage().equals("ja"));
    title = signal(name);
    this.subtitle = subtitle;
}
```

- Components, services, and factory constructors support `@Inject`. Unannotated parameters still use their declared class. A missing token never falls back to the plain type.
- Tokens work with all four provider strategies and runtime value maps. Use `injector.getToken(Header.AppName.class)` for direct lookup in the scope that owns the header.
- A child can override one key without changing the others. Duplicate registrations of the same key in a single scope are rejected.
- Use boxed types such as `InjectionToken<Integer>` for primitive parameters. For parameterized values such as `List<String>`, runtime checks validate the raw class only.

#### Constructor lookup modifiers

Import the annotations from `io.axiora.core`. In particular, use `io.axiora.core.Optional` for the annotation. The default lookup starts at the current component, searches its ancestors, and finally considers automatically discovered view services.

| Modifier | Lookup behavior |
|---|---|
| `@Optional` | Supplies `null` if the requested key has no provider in the allowed scopes. |
| `@Self` | Checks only the current component's registered providers. |
| `@SkipSelf` | Starts at the parent and skips any local registration. |
| `@Host` | Checks the current component and the component whose template contains it, stopping at that parent. |
| `@SkipSelf @Host` | Checks only the immediate parent. |

For example, a component can read both its own label and the label supplied by its immediate parent.

```java
public Panel(
        @Self @Inject(Label.class) String label,
        @Optional @SkipSelf @Host @Inject(Label.class) String parentLabel)
{
    this.label = label;
    this.parentLabel = parentLabel;
}
```

Here `Label` extends `InjectionToken<String>`. The component must register its own label. If the parent omits its label, `parentLabel` is null even if a grandparent provides one.

- Every component is a lookup boundary, including components with no providers. The root has no parent. Explicit root providers and runtime values are local to the root.
- Bounded searches with `@Host` or `@Self` do not fall back to automatically discovered view services. Register a local provider to make a service available in that scope.
- Modifiers also work on service and factory constructor parameters. Lookup starts at the component that owns the provider.
- Combine `@Optional` with any valid search. Use a reference type such as `Integer` if the dependency can be missing. A primitive cannot receive null. Invalid types, circular dependencies, and errors inside a registered provider still fail.
- Combining `@Self` with either `@SkipSelf` or `@Host` is invalid.

#### Interface providers

The demo's [UserDirectory.java](../samples/demo/src/main/java/example/axiora/app/features/users/UserDirectory.java) defines the interface. `UserService` implements it and carries the `@Injectable` annotation. Register the mapping in the parent component using `io.axiora.core.Provider`.

```java
providers =
{
    @Provider(provide = UserDirectory.class, useExisting = UserService.class)
}
```

Request `UserDirectory` in a component or service constructor. The demo uses `useExisting` so that requests for `UserDirectory` and `UserService` return the same instance. Services do not belong in `imports`.

#### Provider strategies

Select one strategy per provider. Omitting the strategy is shorthand for providing the concrete class itself.

| Strategy | Behavior |
|---|---|
| `useClass` | Constructs an injectable implementation and caches it under the requested key. Registering the implementation separately can create a second instance. |
| `useExisting` | Resolves another key in the declaring scope and shares its instance. |
| `useValue` | Supplies one literal. Axiora converts the text to the declared type. |
| `useFactory` | Injects a factory's constructor arguments, calls `get()` on first use, and caches the result in the declaring scope. |

The following example creates a component-local clock. Import `java.time.Clock`, `java.time.ZoneId`, and `java.util.function.Supplier`.

```java
providers =
{
    @Provider(provide = String.class, useValue = "Asia/Tokyo"),
    @Provider(provide = Clock.class, useFactory = ClockFactory.class)
}
```

```java
public record ClockFactory(String zone) implements Supplier<Clock>
{
    @Override
    public Clock get()
    {
        return Clock.system(ZoneId.of(zone));
    }
}
```

A factory must be a public concrete `Supplier<T>` with one public constructor. The factory and its result do not need `@Injectable`. Results must be non-null and assignable to the provider key.

Annotation values use string literals, including the empty string. Supported target types include strings, primitive types, their boxed equivalents, and enums by constant name. Use `@Provider(provide = int.class, useValue = "12")` for a constructor parameter declared as `int`. Without `@Inject`, the exact parameter type is the key, so `Integer.class` is distinct from `int.class`.

To supply an existing object at runtime, pass a map to the view constructor. The injector preserves object identity. Do not also declare the same key in the root's providers.

```java
Clock clock = Clock.systemUTC();
axiora = new AxioraView(App.class, Map.of(Clock.class, clock));
```

For a headless test, use `Injector.forRoot(App.class, Map.of(Clock.class, clock))`. See [ProviderStrategyTest.java](../libraries/core/src/test/java/io/axiora/core/ProviderStrategyTest.java) for examples of overrides, caching, and cycle detection.

#### Component scopes

- A provider on the root is shared by the view. A provider on a child is shared by that child instance and its descendants. Sibling instances with their own providers have separate state. Remounting a child creates a fresh local scope.
- The nearest registration wins. For example, a test component can override the root mapping with `@Provider(provide = UserDirectory.class, useClass = FakeUserService.class)` if the fake implements the interface and carries `@Injectable`.
- For a concrete service, use `@Provider(provide = EditorService.class)` to give each component instance its own service. Dependencies resolve in the scope that owns the service. Register a dependent service locally too if it should use a local override.
- Axiora reports duplicate keys within one component, incompatible implementations, missing interface providers, and circular dependencies.

The demo's [UserService.java](../samples/demo/src/main/java/example/axiora/app/features/users/UserService.java) owns the sample data, name validation, ID allocation, and all list mutations. Each update replaces the stored list with an immutable snapshot. Components read the list and count through computed values and keep their own input drafts.

### Lists and two-way binding

The user list component requests the service through its constructor. The form clears the draft only after the service accepts the name.

```java
private final UserDirectory directory;
public final FormControl<String> name = new FormControl<>("", Validators.required());
public final FormGroup form = new FormGroup(name);
public final Signal<String> newUser = name.value;
public final Computed<List<User>> users;
public final Computed<Integer> userCount;

public UserList(UserDirectory directory)
{
    this.directory = directory;
    users = directory.users();
    userCount = directory.userCount();
}

public void addUser()
{
    if (form.validate() && directory.addUser(newUser.get()))
    {
        form.reset();
    }
}
```

```html
<form novalidate (submit)="addUser()">
    <input type="text" [(axModel)]="name" aria-describedby="name-error">
    <span id="name-error" role="alert">
        <span *axIf="name.touched && name.invalid">{{ i18n('users.required') }}</span>
    </span>
    <button type="submit" [disabled]="form.invalid">{{ i18n('users.add') }}</button>
</form>

<ul>
    <li *axFor="let user of users(); track user.id">
        {{ user.name }}
        <button (click)="removeUser(user)">Delete</button>
    </li>
</ul>

<p *axIf="users().isEmpty()">No users found.</p>
```

See [UserList.java](../samples/demo/src/main/java/example/axiora/app/features/users/list/UserList.java) and [user-list.html](../samples/demo/src/main/java/example/axiora/app/features/users/list/user-list.html) for the complete implementation. Each `User` is a Java record.

### Typed forms and validation

Bind `[(axModel)]` to a public field declared as `Signal<T>` or `FormControl<T>`. Signals retain the original two-way binding API. Use `FormControl` from `io.axiora.forms` to access validation and interaction state in Java and templates.

| Element | Java type | Conversion |
| --- | --- | --- |
| Text, email, password, search, tel, url | `String` | Preserve typed text, including empty strings. |
| Number | `Integer`, `Long`, `Short`, `Byte`, `Float`, `Double`, `BigDecimal` | Empty input becomes `null`. Integral types require an exact integer in range. Invalid input keeps the last model value and sets the error key `number`. |
| Checkbox | `Boolean` | Use the checked state. A null model renders unchecked. |
| Single select | `String` or a supported numeric type | Use the selected option's value. An empty option maps to an empty string or numeric `null`. |

```java
public final FormControl<Integer> age = new FormControl<>(null, Validators.required(),
        Validators.min(18), Validators.max(120));
public final FormControl<Boolean> accepted = new FormControl<>(false, Validators.required());
public final FormControl<String> code = new FormControl<>("", Validators.required(),
        Validators.minLength(2), Validators.maxLength(8), Validators.pattern("[A-Z]+"),
        Validators.custom("reserved", text -> !"ADMIN".equals(text)));
public final FormControl<Integer> department = new FormControl<>(null);
public final FormGroup registration = new FormGroup(age, accepted, code, department);
```

```html
<input type="number" [(axModel)]="age">
<input type="checkbox" [(axModel)]="accepted">
<input type="text" [(axModel)]="code">
<select [(axModel)]="department">
    <option value="">Choose a department</option>
    <option value="1">Engineering</option>
    <option value="2">Sales</option>
</select>
```

- Declare validators in Java or use static HTML attributes `required`, `minlength`, `maxlength`, `pattern`, `min`, and `max`. Attribute rules apply while the element is mounted. Use `novalidate` on the form to let Axiora handle submission feedback.
- `required` rejects null, blank text, and unchecked checkboxes. Length and pattern rules skip empty strings. Patterns use Java full-string matching. Numeric bounds are inclusive. A custom validator returns an error key or `null` for success. `Validators.custom(key, predicate)` returns the key when the predicate is false.
- `field.error` exposes the first error key, with conversion errors taking priority. Use `field.valid`, `field.invalid`, `field.dirty`, and `field.touched` in templates. In Java, read these signals and computed values with `.get()`.
- User edits set `dirty`. Blur sets `touched`. Programmatic `field.set(value)` does not mark a field dirty. `field.reset()` restores its initial value and clears interaction state. Elements also receive `ax-valid` or `ax-invalid`, plus `ax-dirty`, `ax-touched`, and the `aria-invalid` attribute as appropriate.
- `FormGroup` is valid when every field is valid. It is dirty or touched if any field is. Call `form.validate()` in your submit action to mark every field touched and check validity. Call `form.reset()` after successful processing. The [demo form](../samples/demo/src/main/java/example/axiora/app/features/users/list/user-list.html) uses English and Japanese messages.

### Keyed list updates

Use `*axFor="let user of users(); track user.id"` with stable, unique, non-null keys. Keys use Java equality and hash codes. Matching rows keep their DOM nodes and component instances. New item data and `$index` are visible to bindings and event handlers after an update. Removing a key releases the row's resources. Appending a row leaves existing inputs and their selection untouched.

Duplicate or null keys are reported through `ErrorHandler` before the list is modified. A subsequent valid update can recover. Omitting `track` keeps the original full-rebuild behavior. Both modes accept an `Iterable` or `null` for an empty list.

### Computed caching

`computed(() -> ...)` evaluates lazily and caches the result, including `null`. Each read checks the versions of the signals used during the last calculation. Changing a dependency invalidates the result for the next read. Nested computations propagate their dependencies to enclosing effects even on cache hits. Conditional calculations stop tracking inactive branches after reevaluation.

Keep calculations pure. A computation with no signal reads stays cached. Use signal updates and immutable snapshots for data that changes. Failed calculations can be retried on the next read.

## 5. Features in v1.0.0

| Syntax or API | Description |
|---|---|
| `InjectionToken<T>` | Defines a distinct key for a dependency of type `T` |
| `@Inject(Key.class)` | Selects a token for a constructor parameter |
| `@Provider` | Registers a service or binds an interface to an implementation in a component scope |
| `@Injectable` | Makes a service available for constructor injection within a view |
| `@Component` | Associates HTML and CSS with a Java class |
| `[(count)]="count"` | Connects a child input and its matching change event to a parent signal |
| `[count]="count()"` | Passes the value of a parent expression to a child input |
| `(countChange)="onCountChange($event)"` | Delivers a child output to a parent method |
| `signal(initial)` | Creates a reactive value |
| `computed(() -> ...)` | Caches a derived value until a dependency changes |
| `Effect.create(...)` | Tracks signal dependencies and reruns the task when they change |
| `{{ expression }}` | Interpolates values in text and ordinary attributes |
| `(click)="method()"` | Calls a public Java method that returns `void` |
| `(submit)="method()"` | Calls a Java handler and prevents the default form submission |
| `[disabled]="condition"` | Toggles a Boolean attribute |
| `[class.active]="condition"` | Adds or removes a CSS class |
| `[attr.title]="value"` | Updates an HTML attribute |
| `*axModel="name"` or `[(axModel)]="name"` | Binds a text or number input, checkbox, or single select to a typed signal or form control |
| `*axIf="condition"` | Creates or removes DOM nodes based on a condition |
| `*axFor="let user of users()"` | Renders each item in an `Iterable` and exposes its zero-based `$index` |
| `user.name` | Reads a record component or a public field |

### Internationalization (i18n)

Use the **English** and **日本語** buttons in the demo header to change languages without reloading the view. The demo starts in Japanese when the system display language is Japanese and in English otherwise. The window title, document language, translated text, and accessible labels follow the selected locale. Each view has its own locale.

#### HTML translations

The demo uses `{{ i18n(...) }}` in text and attributes so the message files are the single source of translated copy.

```html
<h1>{{ i18n('app.title') }}</h1>
<input placeholder="{{ i18n('users.placeholder') }}">
<p>{{ i18n('users.preview', newUser()) }}</p>
<button aria-label="{{ i18n('users.deleteLabel', user.name) }}">
    {{ i18n('users.delete') }}
</button>
```

Arguments after the key supply `{0}`, `{1}`, and subsequent placeholders. A missing translation displays the key. The header uses `{{ i18n(subtitle) }}` with a key supplied by DI.

#### Optional HTML fallback text

Attribute markers remain available for templates that provide their own fallback text.

- Use `i18n="@@key"` or `i18n="key"` for a text-only element. A bare `i18n` uses the trimmed source text as the key. A description before `@@` is optional. Wrap individual text runs in spans when an element contains nested markup.
- Use `i18n-placeholder`, `i18n-title`, `i18n-alt`, `i18n-label`, or `i18n-aria-label` for attributes. The ARIA attributes `aria-description`, `aria-valuetext`, and `aria-roledescription` are also supported.
- Within a marked text or attribute, each interpolation supplies a positional argument in source order. Use `{0}`, `{1}`, and so on in the translated message. Translators can reorder these arguments. Values render as text, so markup in a name cannot create new elements.

#### Message files

The default bundle is `i18n.messages`. Keep the English messages in [messages_en.properties](../samples/demo/src/main/resources/i18n/messages_en.properties) and Japanese translations in [messages_ja.properties](../samples/demo/src/main/resources/i18n/messages_ja.properties). Both files use UTF-8.

```properties
users.title=ユーザー一覧
users.placeholder=名前を入力
users.preview=プレビュー：{0}
users.delete=削除
users.deleteLabel={0} を削除
```

Axiora checks the selected region and language, then falls back to English for missing keys or unsupported locales. With attribute markers, missing keys retain the original HTML text or attribute, including its interpolated values. Direct translation calls return the key if no entry exists. Messages with arguments use Java `MessageFormat` patterns. Double literal apostrophes in those patterns.

#### Java API

Inject `io.axiora.i18n.I18n` into a constructor or obtain it from the view. Change the locale on the JavaFX Application Thread.

```java
I18n messages = axiora.i18n();
messages.setLocale(Locale.JAPANESE);
String preview = messages.translate("users.preview", "Alex");
```

To add French, create `samples/demo/src/main/resources/i18n/messages_fr.properties`, add a language option that calls `setLanguage('fr')`, and include French in the demo's startup and language selection logic. No framework change is required.

To use a different bundle, provide an instance when constructing the view.

```java
I18n messages = I18n.of("translations.labels", Locale.ENGLISH);
AxioraView view = new AxioraView(App.class, Map.of(I18n.class, messages));
```

### Bootstrap in the desktop demo

The UI library packages [Bootstrap 5.3.9 CSS and JavaScript](https://getbootstrap.com/docs/5.3/getting-started/introduction/), including Popper, in the JAR. The [Bootstrap license](../libraries/ui/src/main/resources/vendor/bootstrap/LICENSE) and [Popper license](../libraries/ui/src/main/resources/vendor/bootstrap/POPPER-LICENSE.md) are included. No CDN connection is needed at runtime. The root component loads Bootstrap first, followed by [styles.css](../samples/demo/src/main/resources/styles.css) for theme overrides. Keep the vendor file unchanged.

The workspace uses a Bootstrap row with `col-12 col-lg-5` and `col-12 col-lg-7`. The panels stack below 992 CSS pixels. Use `card`, `btn`, `form-control`, and `list-group` directly in component templates. Axiora manages application state and Java event handlers. Bootstrap handles interactions declared through its data attributes.

The demo loads [Bootstrap Icons 1.13.1](https://icons.getbootstrap.com/) globally. Use `<i class="bi bi-activity" aria-hidden="true"></i>` in any component. Give icon-only buttons a localized `aria-label`. The bundled stylesheet references [fonts/bootstrap-icons.woff](../samples/demo/src/main/resources/vendor/bootstrap-icons/fonts/bootstrap-icons.woff) as a separate file. Axiora resolves relative WOFF paths in global stylesheets against the stylesheet directory before passing the CSS to JavaFX WebView. The full icon set works offline. The [MIT license](../samples/demo/src/main/resources/vendor/bootstrap-icons/LICENSE) ships with the JAR.

#### Bootstrap JavaScript plugins

Click the version button in the header to open the About modal. The counter uses `AxTooltip`. Avoid applying the Bootstrap tooltip plugin to the same trigger.

The root component declares `globalScriptUrls`. Axiora embeds each trusted classpath script once at the end of the body, in declaration order, before Java bindings mount. Child components use the same scripts. No Java object is exposed to page scripts. Leave this option empty for a script-free template.

Use Bootstrap data attributes directly. For example, these buttons open the existing About dialog and display a tooltip.

```html
<button type="button" data-bs-toggle="modal" data-bs-target="#about-axiora">
    {{ i18n('about.title') }}
</button>
<button type="button" data-bs-toggle="tooltip" data-bs-title="{{ i18n('counter.increment') }}">
    +
</button>
```

Inside a modal, add `data-bs-dismiss="modal"` to the close button. The demo's [bootstrap-init.js](../samples/demo/src/main/resources/bootstrap-init.js) initializes opt-in tooltips and popovers, refreshes them when `data-bs-title` or `data-bs-content` changes, and disposes them when their triggers leave the DOM. This supports translated labels and triggers created by `*axIf` or `*axFor`. Other plugins that require explicit setup can use a separate initialization script listed after the bundle.

### Component style encapsulation

The default setting is `encapsulation = ViewEncapsulation.EMULATED`. Axiora assigns one scope per component class and rewrites CSS selectors to match elements in that template. All instances of a component share its styles. The scope stays on nodes cloned by `*axIf` and `*axFor`.

For example, the following rules in `counter.css` style the `<app-counter>` host and its own buttons. They do not select buttons inside the user list or a nested child component.

```css
:host
{
    display: block;
}

:host(.compact) button
{
    padding: 4px;
}

button:hover
{
    background: #ecf5f3;
}
```

- Use `:host` for the component element and `:host(.compact)` for a conditional host rule. The argument must be a single compound selector.
- Parent styles can target a child host. The child's internal elements have their own scope. Inherited properties and CSS custom properties still flow through the DOM.
- Use `globalStyleUrls` on the root component to load shared stylesheets in order before component styles. The single-file `globalStyleUrl` option is still supported. If both are set, the single file loads last among global styles. Duplicate paths load only once.
- To publish a component's entire stylesheet globally, set `encapsulation = ViewEncapsulation.NONE` on that component. Import `io.axiora.core.ViewEncapsulation` when specifying a mode.
- Scoping applies to `styleUrl`, included fragment stylesheets, and inline `<style>` blocks. Grouping rules such as `@media` and `@supports` retain their conditions. Use flat selectors. Keyframe and font names remain global, so choose distinct names. Put CSS imports in the global stylesheet.

### HTML fragments and stylesheets

To include an HTML fragment, put `<!-- ax-include note.html -->` on its own line. At load time, Axiora replaces the line with the contents of the file. The file must be in the same directory or a subdirectory. Includes can be nested. Each path is relative to the file containing the directive.

Fragments share their parent component's Java instance. Use a child component when you need independent state.

If you place `note.css` alongside `note.html`, `ax-include` loads it automatically. The stylesheet is optional. Axiora loads the stylesheet specified by `@Component.styleUrl` first, then each fragment stylesheet once in the order it first appears. Fragments use the encapsulation setting of their owning component.

### Template expressions

A small Java interpreter evaluates template expressions without JavaScript `eval`. It supports identifiers, signal and computed reads, record properties, strings, numbers, Booleans, `null`, comparisons, logical operators, and selected methods on `List` and `String`.

Event expressions call a public `void` method on the Java component that owns the template. These calls can take arguments.

## 6. Internal architecture

```text
HTML Template / CSS
    │
TemplateCompiler
    │  Normalizes Angular-style attributes to data-ax-* names
    ▼
JavaFX WebView / WebEngine
    │  W3C DOM API
    ▼
DomBinder ─────── Expressions / BindingContext
    │
    ├── Event listener ──→ Java Component method
    │                             │
    └── Effect ←──── Signal / Computed
           │
           └── Updates the affected DOM nodes
```

JavaFX WebView supplies the browser engine that renders the interface.

## 7. Testing

Run these commands from the project root. Use `gradle\gradlew.bat` on Windows.

```bash
./gradle/gradlew test
./gradle/gradlew :axiora-core:coreSmoke
```

Run `./gradle/gradlew :samples:demo:asyncSmoke` to exercise the routed user lookup on JavaFX, including cancellation, retry, failure, and localization.

Run `./gradle/gradlew :axiora-javafx:formsSmoke` on a graphical desktop to exercise real WebView form events, conversion, validation, reset, and cleanup. Run `./gradle/gradlew :axiora-javafx:keyedFocusSmoke` to verify that appending to 1,000 rows preserves focus, text, and selection in a real JavaFX WebView.

The JUnit tests cover stale completions, disposal during requests, interruption, keyed row identity, computed caching, lifecycle ordering, failed mounts, disposal, error reporting, service lifetimes, constructor injection, user management, signal dependency tracking, template normalization, expression parsing, event handler resolution, and component loading. `CoreSmoke` runs headlessly using the JDK's W3C DOM implementation without starting JavaFX WebView.

### Component fixtures

The Gradle test fixture is packaged separately from the runtime. Add `testImplementation testFixtures(project(':axiora-javafx'))` to the test project's dependencies. Import `io.axiora.core.ComponentFixture`. Start JavaFX once for the test process, run fixture operations from a test thread, and call `Platform.exit()` when the process has finished its tests.

```java
Platform.startup(() -> Platform.setImplicitExit(false));
try
{
    var users = new UserService();
    users.clearUsers();
    try (var page = ComponentFixture.mount(App.class, Map.of(UserDirectory.class, users)))
    {
        page.click("button[lang=en]");
        page.assertText("h1", "Component playground");
        page.input("#new-user", "Morgan");
        page.dispatch(".users form", "submit");
        page.assertText(".users .name", "Morgan");
        page.assertAttribute("html", "lang", "en");
    }
}
finally
{
    Platform.exit();
}
```

Provider overrides replace root bindings for the fixture lifetime. Child providers still take precedence. The test owns supplied objects. The fixture closes the view and stage and surfaces unhandled framework errors as assertion failures. Use `page.update(controller -> ...)` for UI-thread controller actions, `page.evaluate(...)` for WebKit checks, and `page.await(description, condition)` for asynchronous assertions with a ten-second timeout.

### Automated desktop checks

Run `./gradle/gradlew desktopCheck` on a graphical desktop for the four JavaFX checks. Run `./gradle/gradlew :samples:demo:renderingSmoke` to isolate the rendering suite. It checks locale switching with a draft in progress, provider isolation, local Bootstrap styles, icon font loading, the About modal, and translated tooltips. The modal test waits for Bootstrap's completion events. After dependencies are cached, add `--offline` to run Gradle without repository access.

### Developer tooling evaluation

The component generator standardizes package layout, filenames, headers, and selectors without changing existing classes. It leaves application-specific registration to the developer.

Hot reload remains experimental design work. Axiora expands fragments and scopes styles before loading one HTML document. Replacing the WebView would recreate the injector, history, drafts, and async tasks. A future development mode should start with stylesheet-only updates, test scope stability, then define state migration and teardown for template edits. For now, restart the demo after editing source resources.

### Desktop checklist

Switch between English and Japanese with a draft name in the form. Verify that the title and labels change while the draft and counter remain intact.

1. Click **+**, **−**, and **Reset**. Check that **Current count** and **Double count** both update correctly.
2. Increase the count to 11. The message should appear. Reduce the count to 10 or below and check that the message disappears.
3. Enter a name. The preview should update and **Add user** should become available.
4. Click **Add user** or press Enter. Check that the list gains one entry and the input clears.
5. Use **Delete** to remove one user and **Clear all** to remove the rest. Check that the empty-list message appears when no users remain.
6. Add a user, click their name, and check the ID on the detail page. Use the back and forward buttons to revisit both pages. Confirm that the header, language, and counter state persist.
7. On a detail page, click **Reload**, **Cancel**, then **Try again**. Return to the list, delete that user, then navigate back to the detail page to see the missing-user message.

### Initial prototype verification

- The original build used the JDK 21 compiler to compile the core and `App`, excluding the JavaFX-specific classes `AxioraView` and `Main`.
- The W3C DOM smoke test passed for template normalization, signals, computed values, interpolation, property binding, `axIf`, `axFor`, Java DOM events, and subscription cleanup.
- The original development environment lacked Gradle and JavaFX, so the initial checks did not cover the full Gradle build, JUnit tests, or desktop behavior, including `axModel`.

## 8. Current limitations and future work

- Child selectors must be lowercase and contain a hyphen, as in `app-counter`. Circular imports are unsupported.
- Update signals on the JavaFX Application Thread. For background results, use `UiExecutor` or a component-owned `AsyncTask`.
- Select bindings support single selection. Attribute validators read static constraints at mount time.
- The compiler supports a subset of Angular-style syntax. Possible additions include hot reload and a JCEF renderer.
- Use only trusted HTML and CSS bundled with the application. Do not load external or user-supplied HTML directly.
- See the [MIT License](../LICENSE) and [name review](RELEASE.md#platform-and-name-review) before redistribution.
