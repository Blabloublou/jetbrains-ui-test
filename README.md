# Changelists settings — UI test (IDE Starter + Driver)

Automated UI scenario: open a **public** sample project in a JetBrains IDE, open **Settings → Version Control → Changelists**, enable **Create changelists automatically**, assert it stays checked, apply **OK**, then reopen settings and assert **persistence**.

Default configuration exercises **IntelliJ IDEA Community** and **PyCharm** (parameterized test). Use `-PchangelistsIde=…` to run a single IDE (see below).

## Prerequisites

- **JDK 21** — resolved via Gradle’s JVM toolchain ([Foojay](https://github.com/gradle/foojay-toolchains) resolver in `settings.gradle.kts` if needed).
- **Display** — a normal desktop session is enough. On **Linux without a physical display** (e.g. CI), use a virtual framebuffer (**Xvfb**); the GitHub workflow uses `xvfb-run` (see [CI](#ci-github-actions)).

## Run

```bash
./gradlew test
```

Run one product only:

```bash
./gradlew test -PchangelistsIde=IC   # IntelliJ IDEA Community
./gradlew test -PchangelistsIde=PY   # PyCharm
```

Gradle maps `-PchangelistsIde` to the `changelists.ide` system property used by the test (`build.gradle.kts`).

## Dependencies and EAP builds

The project uses **`LATEST-EAP-SNAPSHOT`** for `ide-starter` and `driver` artifacts, in line with the [official examples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples). If an **EAP IDE build has expired**, the **`EapLicenseHelper`** JUnit extension (see `src/test/resources/`) skips the test instead of failing the suite.

## CI (GitHub Actions)

The workflow (`.github/workflows/ci.yml`) runs on **Ubuntu**: it installs **Xvfb** and executes **`xvfb-run ./gradlew test -PchangelistsIde=IC`** so the scenario is validated headlessly with **IntelliJ Community only** (shorter and lighter than downloading two IDEs on the runner). Run **`./gradlew test`** locally for **PyCharm** or **both** products.

## Project layout

| Path | Purpose |
|------|---------|
| `testSrc/` | Kotlin tests and helpers |
| `src/test/resources/` | JUnit 5 (`junit-platform.properties`, `META-INF/services/…` for extensions) |

