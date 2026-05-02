# Command Completion — UI tests (IDE Starter + Driver)

Automated harness for **IntelliJ IDEA Ultimate**: clones **[Command-Completion-Lab](https://github.com/Blabloublou/Command-Completion-Lab)** (`Blabloublou/command-completion-lab`, `main`), **`useRelease("2026.1.1")`** for IU (constant in `CommandCompletionIdeContext.kt` — bump when needed), imports the Maven project (Java **23** in the lab’s `pom.xml`), opens **Editor → General → Code Completion → Popup**, then runs **CC-BUG01** from `CommandCompletionScenarios.kt` (see below).

- **Automated (CC-BUG01):** `..` on `invokeForDocumentationStress` → **Write Javadoc** → **Escape** while generating → wait for a stable document → **Undo** until the buffer matches the snapshot taken *before* `..`. The test **passes only if at least two undos** were needed (fragmentation / messy undo stack). If the IDE is fixed so a single undo suffices, this test **fails** (expected for a regression guard). [Command completion](https://www.jetbrains.com/help/idea/command-completion.html).

**CC-BUG01** needs **AI / Write Javadoc** (or equivalent) available in the product under test; without it the step after the lookup may not apply. Other lab rows (e.g. **CC-L01** in the matrix) are **manual** unless you add matching enum entries and driver steps.

Full mapping: [docs/command-completion-lab-matrix.md](docs/command-completion-lab-matrix.md).

**Challenge / exploratory testing (Task #1):** manual-first — see [docs/command-completion-manual-exploration-guide.md](docs/command-completion-manual-exploration-guide.md). Submission framing: [docs/command-completion-submission-notes.md](docs/command-completion-submission-notes.md).

## Prerequisites

- **JDK 21** for Gradle; lab targets **Java 23** (IDE language level / Maven import).
- **Network** for first-time IDE + lab fetch.
- **Display** (or **Xvfb** on Linux CI — see `.github/workflows/command-completion.yml`).
- **`LICENSE_KEY`**: required for unattended **Ultimate** runs (Starter calls `setLicense` when set). Use a GitHub Actions secret on CI; locally, put it in **`.env`** at the repo root (gitignored) or export it in your shell — never commit keys.
- **AI Assistant / ML LLM**: `prepareCommandCompletionIdeContext()` calls **`doNotDisablePaidPluginsOnStartup()`**, allows third-party plugins, **`enablePlugins`** for `com.intellij.ml.llm` (and bundled alias), and **`installPluginFromPluginManager`** if the plugin is not present — **Write Javadoc** in CC-BUG01 still needs a working JetBrains AI / subscription where applicable.

## Run

Optional **`.env`** at the repo root (template: [`.env.example`](.env.example)):

```bash
# .env (gitignored)
LICENSE_KEY=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

On a **non-US keyboard** (e.g. French AZERTY), the driver types the physical keys for the completion speed-search; uncomment and set **`COMMAND_COMPLETION_SPEED_SEARCH_KEYS`** in [`.env.example`](.env.example) (e.g. `zrite` so the on-screen filter reads `write` for **Write Javadoc**).

If a variable is **already set in the environment** when you start Gradle, that value wins over `.env`.

```bash
./gradlew testCommandCompletion   # tag command-completion only
./gradlew test                   # changelists + command completion
```

## Layout (command completion)

| File | Role |
|------|------|
| `CommandCompletionUiTest.kt` | JUnit entry (`@Tag("command-completion")`) |
| `CommandCompletionIdeContext.kt` | `IDETestContext`, JDK 21 SDK for runner, clean import |
| `CommandCompletionTestDriver.kt` | Code Completion settings, **CC-BUG01** driver |
| `data/CommandCompletionCases.kt` | GitHub fixture (`Blabloublou/command-completion-lab`) |
| `data/CommandCompletionScenarios.kt` | Scenario metadata (**CC-BUG01** today) |

## Dependencies & EAP

**`LATEST-EAP-SNAPSHOT`** ide-starter/driver ([examples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples)). **`EapLicenseHelper`** may **skip** if the IDE build expired (`src/test/resources/`).

## CI

- **Command completion**: `.github/workflows/command-completion.yml` → `xvfb-run ./gradlew testCommandCompletion`. Configure GitHub Actions repository secret **`LICENSE_KEY`** (Ultimate).
- **Changelists**: `.github/workflows/ci.yml` → `xvfb-run ./gradlew test -PchangelistsIde=IC`.

---

## Changelists settings (additional suite)

**Settings → Version Control → Changelists** persistence (IC + PyCharm):

```bash
./gradlew test -PchangelistsIde=IC
./gradlew test -PchangelistsIde=PY
```

Shared: **`testSrc/`**, **`src/test/resources/`**.
