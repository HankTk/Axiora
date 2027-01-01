# Axiora 1.0.0 release notes

Released locally on 2026-12-28 under the [MIT License](../LICENSE). Copyright 2026 Axiora contributors. Third-party materials retain their corresponding terms. No external registry upload or public release has been made.

## What's included

The platform ZIP contains the source tree, Gradle wrapper, [API guide](API.md), five offline Javadoc indexes, versioned Maven repository ZIP, counter example ZIP and native desktop demo ZIP. Extract the demo separately and launch demo-1.0.0/bin/demo or demo-1.0.0/bin/demo.bat. Use a matching JDK. The [README](README.md) explains building and running the examples.

## Compatibility and migration

Use matching 1.0.0 coordinates for all five libraries and test fixtures. Change a checkout-based Maven URL to `build/repository/1.0.0`. For an extracted repository, use the directory containing `io`. This rename requires a source migration. Update Java imports to `io.axiora`, use `AxioraView`, and rebuild with the `io.axiora:axiora-*` artifacts. Update templates to `*axIf`, `*axFor`, `*axModel` or `[(axModel)]`, and `ax-include`. Update form state selectors to the `ax-` prefix.

Within 1.x, documented application APIs target source and binary compatibility. Breaking changes to these APIs require a major version. Test fixtures, internal binding classes, generated DOM structure and undocumented JavaScript bridges may evolve independently. Keep templates and scripts under application control.

## Platform and name review

The macOS Apple Silicon distribution is built locally. Windows and Linux runtime verification remains pending. The manual desktop workflow covers installation, unit and graphical tests, packaging and offline startup on macOS, Windows and Ubuntu with JDK 21 and 25. It does not publish artifacts. Run it in a hosted repository before advertising those targets as verified.

The Axiora name and namespace need a new availability review before external publication. No trademark clearance is implied.

## Verification

Run `./gradle/gradlew build releaseCheck releaseZip` with the wrapper, then `bash scripts/verify-distribution.sh` with cached dependencies. The following performance baseline was recorded for 0.9.0.

## Reproduction and measurements

Use a graphical desktop, the checked-in Gradle wrapper and a matching ARM64 JDK on Apple Silicon. Set JAVA_HOME to the JDK under test. Cache wrapper, plugin and library dependencies before the offline run.

```sh
./gradle/gradlew --offline releaseCheck build --rerun-tasks
./scripts/verify-distribution.sh
```

The compilation target is Java 21. The reference runtime is JDK 21 with JavaFX 21.0.8. Java 25 is an evaluated alternative with the same JavaFX version. JavaFX graphics uses a deprecated Unsafe memory operation on JDK 25. Its warning remains visible. Recheck with newer JavaFX before extending support to later JDKs. No Windows or Linux certification is implied.

| Temurin on macOS ARM64 | Startup (ms) | Keyed append median / p95 (ms) | Used heap after 1 / 6 / 11 closes (MiB) |
| --- | ---: | ---: | ---: |
| 21.0.13.1 | 1671.5 | 0.669 / 0.896 | 22.39 / 20.78 / 20.82 |
| 25.0.5.1 | 1643.7 | 0.603 / 0.865 | 20.12 / 20.37 / 20.68 |

[ReleaseSmoke](../samples/demo/src/test/java/example/axiora/ReleaseSmoke.java) measures one startup from immediately before JavaFX startup to the first verified list DOM. It excludes JVM launch and does not measure first paint. The workflow adds a name containing literal markup, opens the asynchronous detail view, returns to the list and deletes the user. Each of 11 fresh mounts then runs five list/detail round trips with an in-flight lookup and closes the view. Heap samples follow an FX queue barrier and a GC request. These observations exclude native WebKit memory and cannot rule out leaks.

[KeyedFocusSmoke](../libraries/javafx/src/smoke/java/io/axiora/template/KeyedFocusSmoke.java) times 21 synchronous signal updates from 1,000 to 1,001 items with prebuilt lists. It excludes rollback and painting and verifies input identity, focus, draft and selection. The figures are single-run diagnostics, not pass thresholds. Compare multiple runs on the same machine before drawing performance conclusions.

## Trusted templates

Treat component templates, styles, scripts, translations and resource paths as application code. Templates can invoke controller methods and bundled scripts execute in the WebView. The expression parser, CSS scoping and DI boundaries provide no sandbox. Never pass downloaded HTML, user strings or arbitrary URLs to the template loader, script evaluator or WebEngine. Do not expose privileged Java objects to untrusted pages.

Keep user data in signals and render names through text interpolation. The release workflow checks that `<b>Morgan</b>` stays literal across screens. Text handling does not validate links, style values or executable attributes. Allowlist destinations and schemes separately and keep scripts and event expressions developer-controlled.

## Dependency inventory

| Scope | Component | License evidence and packaging |
| --- | --- | --- |
| Both desktop apps | OpenJFX 21.0.8 base, controls, graphics, media, web | Maven metadata lists GPLv2 with Classpath Exception. [SDK notices](../licenses/javafx-21.0.8) include module terms and third-party files for WebKit, media and other native code. Both ZIPs include these under licenses. |
| UI | Bootstrap 5.3.9 and bundled Popper | MIT notices from [vendor/bootstrap](../libraries/ui/src/main/resources/vendor/bootstrap) are in the application resources and distribution. |
| Demo | Bootstrap Icons 1.13.1 CSS and font | [MIT notice](../samples/demo/src/main/resources/vendor/bootstrap-icons/LICENSE) accompanies the assets and distribution. |
| Counter sample source | Gradle wrapper 9.8.0 | [Distribution terms and notices](../gradle/gradle/wrapper/notices) accompany the wrapper. The Gradle distribution is downloaded separately. |
| Build and tests | OpenJFX Gradle plugin 0.1.0, JUnit Jupiter 5.10.2 and Platform 1.10.2 | Build and test classpaths only. These artifacts are absent from the desktop runtime. |

The Java runtime is supplied by the user. The local Maven repository contains Axiora artifacts only. The verification script checks license files in the unpacked applications. Before public redistribution, confirm corresponding source availability and third-party obligations for each target platform. This inventory records the bundled materials and does not certify legal compliance.
