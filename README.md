# jetbrains-ui-test

Tests UI d’IDE JetBrains avec [intellij.tools.ide.starter](https://github.com/JetBrains/intellij-community/blob/master/tools/intellij.tools.ide.starter/README.md).

## Phase 1 — Squelette (reproductible)

| Élément | Choix |
| ------- | ----- |
| Arborescence | `settings.gradle.kts`, `build.gradle.kts`, `testSrc/…`, `resources/` (comme [intellij.tools.ide.starter.examples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples)) |
| Versions | **Identique** à [build.gradle.kts des exemples](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/build.gradle.kts) (Kotlin **2.3.0**, toolchain **21**, dépôts Maven, JUnit BOM **5.12.2**, kodein / coroutines / jackson / FUS, **`LATEST-EAP-SNAPSHOT`** explicitement sur chaque ligne `ide-starter*` / `driver-*`). |
| SDK projet (`JdkDownloaderFacade`) | **Non** pour la fixture actuelle — même idée que `IdeaJUnit5ExampleTest.openGradleJitPack` : petit dépôt Gradle public sans `.setupSdk()`. Pour un projet Java/Maven lourd, reprendre le pattern `jdk21.toSdk()` de [UiTestWithDriver.kt](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/testSrc/com/intellij/ide/starter/examples/driver/UiTestWithDriver.kt). |
| Licence IDE | **IntelliJ IDEA Community** (`IdeProductProvider.IC`) + **`TestCase.useRelease()`** (canal release pour IC). Pas de `LICENSE_KEY`. Pour **Ultimate**, utiliser `IdeProductProvider.IU`, `.setLicense(System.getenv("LICENSE_KEY"))` et documenter la variable. |
| Projet de test public | [jitpack/gradle-simple](https://github.com/jitpack/gradle-simple) (Gradle minimal, même famille que `IdeaCases.GradleJitPackSimple`), branche **master**, commit **abbeb794eb3ae7d9926f5bd7de58477abcbaa906**. |

## Exécution locale (sans Docker)

Le dépôt inclut le **Gradle Wrapper** (`./gradlew`, aligné sur les exemples : **8.14**, distribution via **cache-redirector.jetbrains.com** comme [intellij.tools.ide.starter.examples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples)).

### Prérequis

| Besoin | Rôle |
| ------ | ---- |
| **JDK 21** | Toolchain du projet (`build.gradle.kts`) : compilation et exécution des tests JUnit. |
| **JDK 17** | Requis pour exécuter le wrapper **7.3.3** de [jitpack/gradle-simple](https://github.com/jitpack/gradle-simple) dans l’IDE. Ordre de résolution dans le test : **`JAVA_GRADLE_SYNC_HOME`**, puis **`/opt/java17-for-gradle`** (chemin fixe optionnel sous Linux), puis **`/usr/libexec/java_home -v 17`** (macOS), puis chemins OpenJDK 17 usuels sous Linux. |
| **Git** | Clonage / reset du dépôt de fixture par le Starter. |
| **Réseau** | Premier lancement : téléchargement d’**IntelliJ IDEA Community** pour **votre OS** (macOS / Linux / Windows), puis caches Gradle / projet. |

**macOS** — installer un JDK 17 (ex. **Temurin** : `brew install --cask temurin@17`). Le test tente déjà `java_home -v 17` si tu n’exportes rien ; pour forcer un chemin :

```bash
export JAVA_GRADLE_SYNC_HOME="$(/usr/libexec/java_home -v 17)"
```

**Linux** — exemple avec OpenJDK 17 du paquet :

```bash
export JAVA_GRADLE_SYNC_HOME=/usr/lib/jvm/java-17-openjdk-amd64
```

Sur une machine **sans affichage graphique**, tester avec **`xvfb-run -a`** devant la commande Gradle (paquet `xvfb`).

**Windows** — après installation d’un JDK 17 :

```powershell
$env:JAVA_GRADLE_SYNC_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot"
.\gradlew.bat test --tests com.jetbrains.ui.changelists.ChangelistsSettingsUiTest
```

### Lancer les tests

**Toute la suite** (recommandé si tu veux « `./gradlew test` et tout est vert ») :

```bash
./gradlew test
```

Cela exécute le test UI principal `ChangelistsSettingsUiTest` (scénario Settings avec le **driver** UI). Le premier run peut être long (téléchargement IC + import du projet).

Commande explicite du test de la consigne :

```bash
./gradlew test --tests com.jetbrains.ui.changelists.ChangelistsSettingsUiTest
```

Compilation sans lancer l’IDE :

```bash
./gradlew compileTestKotlin
```

Artefacts locaux : **`build/`** (Gradle), **`out/`** (cache / binaires du Starter) — voir [`.gitignore`](.gitignore). En cas de cache incohérent : supprimer **`out/`** puis relancer.

**Mémoire** : IC + sync Gradle peuvent consommer plusieurs Go de RAM ; un **code 137** indique souvent un manque de mémoire.

**Test UI Settings (driver)** : le SDK s’appuie sur le dialogue **« Settings »** et l’arbre **« Settings categories »** ([Integration Tests: UI Testing](https://plugins.jetbrains.com/docs/intellij/integration-tests-ui.html)). Éviter de désactiver l’indexation de façon agressive : le panneau Settings peut rester vide côté driver. Le premier run est souvent long (téléchargement IC + import).

### Mode Starter utilisé dans ce dépôt

Le scénario est implémenté en **driver UI** via `runIdeWithDriver` dans `ChangelistsSettingsUiTest`.
L’IDE testé tourne dans un processus séparé et les artefacts de run sont stockés sous `out/ide-tests/`.

### Debug distant d’un test Starter (port 5005)

Pour déboguer le code exécuté **dans l’IDE lancé par Starter** :

1. Créer une configuration **Remote JVM Debug** :
   - Host : `localhost`
   - Port : `5005`
2. Lancer le test (`./gradlew test --tests ...`).
3. Quand Starter indique l’attente du debugger sur `5005`, attacher la configuration distante.

Option utile dans IntelliJ : activer la registry `debugger.auto.attach.from.console`.

---

## Scénario (tâche 1)

Le test `ChangelistsSettingsUiTest` ouvre la fixture ci-dessus, puis :

1. **Settings** → **Version Control** → **Changelists**
2. Coche **Create changelists automatically**
3. Vérifie que la case reste cochée
4. **OK**

**UI de l’IDE en anglais** : libellés du test (`Version Control`, `Create changelists automatically`, etc.).

## Versions JetBrains (Starter / Driver)

Le projet suit volontairement les [exemples officiels](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/build.gradle.kts) avec **`LATEST-EAP-SNAPSHOT`** sur toutes les dépendances Starter / Driver.

Ressources JUnit : `resources/junit-platform.properties` + enregistrement SPI de `EapLicenseHelper` (même emplacement que dans les exemples).

## CI / DI (freeze & publication d’artefacts)

Par défaut, ce dépôt tourne avec le comportement Starter standard (**`NoCiServer`**) : les tests fonctionnent localement, mais la publication enrichie d’artefacts et le reporting CI détaillé des freezes/exceptions ne sont pas branchés à un backend CI dédié.

Pour une intégration avancée (TeamCity ou autre), il faut surcharger le DI Kodein (`CIServer`, éventuellement `ErrorReporter` / `FailureDetailsOnCi`) comme dans la doc Starter Core. Ce n’est pas requis pour la mission fonctionnelle.

## Extensions JUnit5 Starter

Le dépôt active l’autodétection d’extensions JUnit (`resources/junit-platform.properties`) et enregistre `EapLicenseHelper`.

Aucune extension `@ExtendWith` du module `intellij.tools.ide.starter.junit5/config` n’a été ajoutée pour le moment : le scénario courant est stable sans couche supplémentaire, et cela évite d’introduire de la complexité non nécessaire.
