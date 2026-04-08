# Dépendances retirées du `build.gradle.kts`

Ce document décrit ce qui a été enlevé du bloc `dependencies` lors du nettoyage, et à quoi chaque artefact sert **en général** dans l’écosystème IntelliJ / IDE Starter. Ici elles étaient **redondantes** (déjà apportées en transitif) ou **non utilisées** par le code du dépôt.

---

## Stack JetBrains IDE Starter / Driver

### `ide-metrics-collector`

Collecte de métriques pendant l’exécution des tests IDE (données de performance, événements internes selon la configuration du starter). Elle est **déjà une dépendance** de `ide-metrics-collector-starter`, donc une ligne dédiée dupliquait le graphe sans changer la version effective.

### `ide-performance-testing-commands`

Commandes / API orientées **tests de performance** (souvent réutilisées avec le starter). Elle est **déjà tirée** par `ide-starter` (via `ide-starter-junit5`, `ide-starter-driver`, etc.).

### `driver-client` et `driver-model`

- **`driver-client`** : client RPC / protocole pour parler au processus IDE piloté par le test.
- **`driver-model`** : modèle des composants UI exposés côté driver.

Le test n’importe que **`driver-sdk`**, qui dépend déjà de **client** et **model**. Les lignes séparées n’ajoutaient rien de plus que ce graphe transitif.

---

## Utilitaires « généraux »

### `org.kodein.di:kodein-di-jvm`

**Kodein** : bibliothèque d’**injection de dépendances**. Le starter et les modules IDE l’utilisent en interne ; la dépendance est **déjà résolue** via `ide-starter-squashed` / `ide-starter-junit5` / `ide-starter-driver`. La version déclarée localement (`7.20.2`) ne déterminait **pas** la version réelle sur le classpath : voir *Résolution de versions Gradle* ci‑dessous.

### `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm`

**Coroutines Kotlin** pour du code asynchrone côté JVM. Aucun import dans les sources de test du projet ; la plateforme IntelliJ emporte en outre souvent sa propre variante (`org.jetbrains.intellij.deps.kotlinx:…`). La ligne était **inutile** pour le code actuel.

### `com.fasterxml.jackson.core:jackson-databind`

**Jackson** : sérialisation / désérialisation JSON. Utilisé massivement **en transitif** par la plateforme IntelliJ et le starter. La version fixée localement (`2.16.0`) ne déterminait **pas** la version réelle : voir *Résolution de versions Gradle* ci‑dessous.

### Résolution de versions Gradle (Kodein / Jackson)

Quand tu déclares une dépendance **directe** (`kodein-di-jvm:7.20.2`, `jackson-databind:2.16.0`) **et** que d’autres bibliothèques (ici la chaîne JetBrains / IntelliJ Platform) demandent **la même bibliothèque** mais à une **autre version**, Gradle **fusionne** les demandes :

- Un **BOM** (*Bill of Materials*, par ex. `jackson-bom`) peut **contraindre** toute la famille Jackson sur une version unique (souvent plus récente que celle écrite à la main).
- Sinon Gradle applique en général une **résolution de conflit** (souvent « garder la version la plus haute » compatible avec les contraintes).

Résultat : **sur le classpath au moment du `test`**, c’est la version **retenue par le graphe JetBrains** qui compte (ex. Jackson `2.19.x`, Kodein `7.26.x`), pas forcément celle du `build.gradle.kts`. Les lignes directes **redondantes** ne faisaient donc qu’ajouter du bruit : elles ne « figeaient » pas réellement la version.

### JUnit 5 (`junit-bom`) : exemple GitHub vs classpath réel

Le module d’exemple [`intellij.tools.ide.starter.examples` dans **intellij-ide-starter**](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/build.gradle.kts) déclare encore `platform("org.junit:junit-bom:5.12.2")`. En pratique, **`ide-starter-driver`** (et le reste du graphe `LATEST-EAP-SNAPSHOT`) impose une contrainte sur une **version plus récente** du BOM JUnit (au moment de la vérification : **5.13.4**). Gradle **unifie** donc le classpath sur cette version : le `5.12.2` du copier-coller **ne changeait pas** la version réelle des jars JUnit.

On **ne peut pas** supprimer entièrement les dépendances JUnit du projet : il faut au minimum `junit-jupiter` sur le **classpath de compilation** des tests (`compileTestKotlin`) pour résoudre `@Test`, extensions, etc. Les seules api JUnit tirées uniquement en **runtime** par le starter ne suffisent pas à compiler nos fichiers.

Pour éviter un numéro de BOM **à la fois inutile et trompeur**, ce dépôt aligne explicitement le BOM sur la **ligne effective** du graphe starter (**`5.13.4`**), révisable avec `./gradlew dependencyInsight --dependency junit-bom --configuration testRuntimeClasspath` quand JetBrains montera la contrainte.

---

## FUS (reporting JetBrains)

**FUS** (*Feature Usage Statistics*) est le mécanisme d’**agrégation d’événements d’usage** dans les produits JetBrains (actions fréquentes, flux dans l’IDE, etc.), en vue d’**améliorer le produit** et d’alimenter des statistiques (souvent anonymisées). Ce n’est pas « ton » code métier : c’est de l’**infrastructure interne** à la plateforme et aux pipelines de données JetBrains.

Les paquets **`ap-validation`** / **`model`** côté Maven servent typiquement à des **schémas, validation ou modèles** liés au *reporting* FUS (outils internes ou pipelines qui consomment ces événements). Dans un dépôt de **tests UI** qui se contente de lancer l’IDE et de vérifier l’interface, tu n’as en général **pas besoin** de les déclarer toi‑même : l’IDE et le starter tirent déjà ce qu’il faut pour tourner (`ap-validation-all`, modules `statistics`, etc. selon le graphe).

### FUS et CI : est-ce « pertinent » ?

**Oui, le volet FUS peut exister pendant un run en CI** : l’IDE lancé par le starter exécute toujours une bonne partie de la **plateforme** (dont des modules liés aux statistiques / télémétrie). Ça ne signifie pas qu’il faille ajouter **`ap-validation`** / **`model`** dans ton `build.gradle.kts` : ces artefacts servent surtout à des **outils externes** ou du code qui **valide des schémas** ou traite des **exports** FUS. Pour un pipeline qui fait seulement `./gradlew test` + scénario UI, **la CI n’a pas besoin** de ces dépendances **déclarées** : l’IDE sous test charge déjà ses propres libs.

En résumé : **FUS « en CI »** = comportement interne de l’IDE / produit ; **`ap-validation:76` dans Gradle** = dépendance de **projet** pour du tooling autour des schémas — ce n’est **pas** la même chose.

### Quand déclarer FUS *dans ce dépôt* ?

- Code ou jobs qui **valident / parsent explicitement** des événements ou rapports FUS produits par les tests.
- **Contrainte interne** sur une version précise de ces artefacts (cas rare pour un scénario Settings).

Sans cela, les coordonnées retirées — **`com.jetbrains.fus.reporting:ap-validation:76`** et **`…:model:76`** — restaient du **bruit** : **non référencées** dans le code ni la config ; le graphe starter / plateforme suffit pour l’IDE sous test.

---

## Ce qui reste dans le build (rappel)

- **`ide-starter-squashed`**, **`ide-starter-junit5`**, **`ide-metrics-collector-starter`**, **`ide-starter-driver`**, **`driver-sdk`** : socle minimal pour lancer l’IDE et piloter l’UI comme dans les tests actuels.
- **JUnit 5** (`junit-bom` aligné sur la contrainte effective du starter + Jupiter + launcher) : compilation et exécution des tests.

Les **repositories** Maven (dont le miroir Grazie) n’ont pas été modifiés : ils restent nécessaires pour résoudre les dépendances **transitives** de la plateforme, même après simplification du bloc `dependencies`.
