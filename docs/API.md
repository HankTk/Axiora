# Axiora 1.0.0 API guide

English | [日本語](API.ja.md)

Open the following indexes in the extracted release bundle. Each Maven module also includes a Javadoc JAR and a source JAR.

| Module | Starting points |
| --- | --- |
| [Reactive](../api/axiora-reactive/index.html) | Use Signal for mutable state and Computed for cached derived values. Update collections by replacing the list. |
| [Forms](../api/axiora-forms/index.html) | Bind a FormControl through axModel. Group controls with FormGroup and check validation before changing a service. |
| [Core](../api/axiora-core/index.html) | Declare a Component with a selector and template. Use constructor injection for services, Input and Output for parent communication, and DestroyRef for cleanup. |
| [JavaFX](../api/axiora-javafx/index.html) | Construct AxioraView on the JavaFX application thread, attach view() to a scene and close the view on shutdown. Use UiExecutor for delivery from background tasks. |
| [UI](../api/axiora-ui/index.html) | [Reusable UI controls](README.md#reusable-ui-controls) — 35 controls including inputs, date picker, dialog, tabs, tree, chart, table and editable grid |

## First component

The [counter](../samples/counter/src/main/java/sample/counter/Counter.java) owns a signal and updates it on click. Its [template](../samples/counter/src/main/java/sample/counter/counter.html) displays the computed text without a manual render call. See the [launcher](../samples/counter/src/main/java/sample/Launcher.java) for JavaFX startup and disposal.

Extract the repository ZIP into a directory named repository inside the release directory. From the release directory run the following command with a matching JDK and Gradle dependencies available.

```sh
./gradle/gradlew -p samples/counter -PaxioraRepository="$PWD/repository" run
```

On Windows use `gradle\gradlew.bat` and provide an absolute repository path. For routing, localization and asynchronous user lookup, run `./gradle/gradlew :samples:demo:run` and open a user from the list. The [complete guide](README.md) covers template syntax, component lifetimes, providers and test fixtures.
