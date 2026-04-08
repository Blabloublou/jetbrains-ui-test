# jetbrains-ui-test

Test fonctionnel avec [intellij.tools.ide.starter](https://github.com/JetBrains/intellij-community/blob/master/tools/intellij.tools.ide.starter/README.md) et le [dépôt d’exemples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples).

## Tâche couverte (100 %)

Le test `ChangelistsSettingsUiTest` :

1. Lance **IntelliJ IDEA Community** (release) et ouvre le dépôt public **[jitpack/gradle-simple](https://github.com/jitpack/gradle-simple)** (branche `master`, commit `abbeb794eb3ae7d9926f5bd7de58477abcbaa906`).
2. Ouvre **Settings** → **Version Control** → **Changelists**.
3. Coche **Create changelists automatically** et vérifie qu’elle **reste cochée**.
4. Clique **OK**.

L’IDE est forcé en **anglais** (`en` / `US`) pour correspondre aux libellés du test.

## Prérequis

| Élément | Détail |
| ------- | ------ |
| **JDK 21** | Toolchain Gradle du projet (compilation + JVM qui lance JUnit). |
| **JDK 17** | Le wrapper Gradle **7.3.3** du projet importé ne tourne pas sous JDK 21. Exporte `JAVA_GRADLE_SYNC_HOME` vers la racine d’un JDK 17, ou laisse la fixture détecter un JDK 17 (macOS : `/usr/libexec/java_home -v 17` ; Linux : chemins OpenJDK usuels ou `/opt/java17-for-gradle`). |
| **Git**, **réseau** | Clone du projet de fixture ; premier run : téléchargement d’IC. |
| **Linux sans display** | Préfixer avec `xvfb-run -a` (paquet `xvfb`). |

## Commandes

```bash
./gradlew test --tests com.jetbrains.ui.changelists.ChangelistsSettingsUiTest
```

Compilation des tests sans lancer l’IDE :

```bash
./gradlew compileTestKotlin
```

Caches locaux : `build/`, `out/` (voir [`.gitignore`](.gitignore)).

## Build

Aligné sur les [exemples officiels](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/build.gradle.kts) : Kotlin **2.3.0**, toolchain **21**, dépôts Maven identiques, artefacts starter/driver en **`LATEST-EAP-SNAPSHOT`**, dépendances réduites au nécessaire. BOM JUnit **5.13.4** (version effective imposée par le graphe `ide-starter-driver` à la résolution).

## Branche « bonus »

Le dépôt garde sur la branche locale **`bonus/mission-extras`** un instantané avec : README étendu, dossier `docs/`, `EapLicenseHelper` + ressources JUnit SPI, etc. Pour des ajouts hors consigne (doc, CI complète, helpers), partir de `main` et créer par exemple `bonus/<sujet>`.

```bash
git checkout bonus/mission-extras   # voir l’ancienne arborescence « riche »
git checkout main
git checkout -b bonus/mon-idee     # nouvelles idées depuis le socle minimal
```
