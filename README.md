# Command Completion — UI tests (IDE Starter + Driver)

Automated harness for **IntelliJ IDEA Community**: IDE Starter clones the public fixture **`Blabloublou/command-completion-lab`** (`main`), imports the Maven project, applies a quick **Editor → General → Code Completion** settings check, then runs scenario in **a single IDE session**.

## Run

```bash
./gradlew testCommandCompletion   # tag command-completion only
./gradlew test                  # changelists + command completion
```

`testCommandCompletion` drives **all** mapped scenarios back-to-back in one IDE process.

## Dependencies & EAP

Artifacts use **`LATEST-EAP-SNAPSHOT`** ([upstream examples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples)). **`EapLicenseHelper`** (`src/test/resources/`) **skips** runs when the IDE build is expired.

## CI

- **Command completion**: `.github/workflows/command-completion.yml` — `xvfb-run ./gradlew testCommandCompletion` (clone happens inside the test JVM).
- **Changelists**: `.github/workflows/ci.yml` — `xvfb-run ./gradlew test -PchangelistsIde=IC`.

---

## Changelists settings (additional suite)

Opens **Settings → Version Control → Changelists**, toggles **Create changelists automatically**, applies **OK**, reopens settings and checks persistence. Parameterized for **IC** and **PyCharm**:

```bash
./gradlew test -PchangelistsIde=IC
./gradlew test -PchangelistsIde=PY
```

`-PchangelistsIde` maps to `changelists.ide` in `build.gradle.kts`.

Shared tree: **`testSrc/`** (Kotlin tests), **`src/test/resources/`** (JUnit / extensions).
