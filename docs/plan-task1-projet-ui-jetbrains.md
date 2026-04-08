# Plan : projet professionnel pour la Task #1 (IntelliJ IDE Starter)

Document de référence (copie du plan d’implémentation). Tu peux le mettre à jour au fil du stage.

**Références rapides**

- [intellij.tools.ide.starter README](https://github.com/JetBrains/intellij-community/blob/master/tools/intellij.tools.ide.starter/README.md)
- [intellij-ide-starter — Examples](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples)
- [UiTestWithDriver.kt](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/testSrc/com/intellij/ide/starter/examples/driver/UiTestWithDriver.kt)

---

## Contexte actuel

- Workspace quasi vide : [README.md](../README.md) minimal, règle Cursor dans [.cursor/rules/jetbrains-ui-intern-task.mdc](../.cursor/rules/jetbrains-ui-intern-task.mdc).
- Référence officielle à copier structurellement : module **Examples** du repo [intellij-ide-starter](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.examples) (Gradle, versions, sources de test, dépendances `starter` / `junit5` / driver).
- Exemple de test cible : [UiTestWithDriver.kt](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/testSrc/com/intellij/ide/starter/examples/driver/UiTestWithDriver.kt) (`Starter.newContext`, `GitHubProject.fromGithub`, `runIdeWithDriver`, `ideFrame { ... }`).

## Phase 1 — Squelette du dépôt (reproductible)

1. **Arborescence** : racine avec `settings.gradle.kts`, `build.gradle.kts` (ou équivalent multi-module si tu préfères séparer `testSrc`), dossier `testSrc` avec un package clair (par ex. `com.jetbrains.ui.changelists` ou ton propre namespace).
2. **Alignement versions** : reprendre les **mêmes groupes / versions d’artefacts** que dans [intellij.tools.ide.starter.examples/build.gradle.kts](https://github.com/JetBrains/intellij-ide-starter/blob/master/intellij.tools.ide.starter.examples/build.gradle.kts) (révision du starter, Kotlin, JUnit 5). Éviter des combinaisons « au feeling » : une fois figées, le build reste stable.
3. **JDK** : comme l’exemple, utiliser `JdkDownloaderFacade` (ex. `jdk21`) pour le SDK du projet ouvert dans l’IDE, **si** le projet GitHub choisi le requiert ; sinon documenter le cas sans SDK explicite.
4. **Licence IDE** : si tu utilises **Idea Ultimate** (`IdeProductProvider.IU`), prévoir `System.getenv("LICENSE_KEY")` comme dans l’exemple et documenter la variable dans le README. Alternative **Community** (`IdeProductProvider.IC` / produit public selon la doc du starter) pour simplifier la prise en main des relecteurs **sans** clé — à valider selon les APIs disponibles dans la version du starter que tu pins.
5. **Projet de test public** : choisir un dépôt GitHub **stable** (branche + **commit hash** fixé, comme dans `UiTestWithDriver`) pour éviter les ruptures silencieuses. Petit projet Gradle/Maven bien supporté par l’import IDE.

## Phase 2 — Implémentation du scénario (cœur de la consigne)

1. **Démarrage du contexte** : `Starter.newContext(CurrentTestMethod.hyphenateWithClass(), TestCase(IdeProductProvider.…, GitHubProject.fromGithub(...)))`, puis chaîne typique `.setupSdk(...)` si nécessaire, `.setLicense(...)`, `.prepareProjectCleanImport()` — reprendre l’ordre et les extensions JUnit 5 des exemples [junit5](https://github.com/JetBrains/intellij-ide-starter/tree/master/intellij.tools.ide.starter.junit5).
2. **Navigation Settings** : dans `runIdeWithDriver { ... }` / `useDriverAndCloseIde`, enchaîner :
   - attente indexation si besoin (`waitForIndicators` / smart mode selon patterns de l’exemple) ;
   - ouverture de **Settings** (raccourci ou action plateforme via le driver — à valider par essai : `ShowSettings` / entrée menu selon l’API driver disponible dans ta version) ;
   - arbre ou recherche : **Version Control** → **Changelists** ;
   - localiser la case **Create changelists automatically**, la cocher si besoin ;
   - **assertion** : état coché (API checkbox du driver) ;
   - clic **OK** (ou Apply + fermeture selon comportement du dialogue).
3. **Robustesse** : libellés UI peuvent varier légèrement selon langue / produit ; viser des sélecteurs **stables** (accessibilité / composants du driver SDK) et, si indispensable, une correspondance sur texte anglais cohérent avec l’IDE téléchargé. Éviter les `Thread.sleep` bruts ; préférer `waitFound` / timeouts du framework.
4. **Nettoyage** : s’assurer que l’IDE se ferme proprement (pattern `useDriverAndCloseIde` déjà dans l’exemple).

## Phase 3 — Finitions « livret pro » (README et dépôt)

1. **README** (remplacer le placeholder actuel) : objectif du repo, prérequis (JDK pour **lancer les tests**, espace disque pour téléchargement IDE), variables d’environnement (`LICENSE_KEY` si IU), commande Gradle pour exécuter le test, lien vers la doc Starter, **limitation** éventuelle (macOS vs Linux pour CI).
2. **Fichiers standards** : `LICENSE` (Apache-2.0 ou MIT selon ton choix, cohérent avec les dépendances), `.gitignore` (builds, caches IDE, dossiers de run du starter).
3. **Qualité Kotlin** (léger) : plugin `org.jetbrains.kotlin.jvm` + option **ktlint** ou `detekt` en **warning** — sans sur-configurer ; rester aligné avec l’exemple JetBrains.

## Phase 4 — Améliorations / features en plus (optionnel mais impressionnant)

| Idée | Intérêt | Note |
|------|---------|------|
| **Pinning** de version IDE (`UseLatestDownloadedIdeBuild` vs version explicite) | Reproductibilité pour la revue et la CI | Extensions JUnit 5 listées dans la [doc Starter](https://github.com/JetBrains/intellij-community/blob/master/tools/intellij.tools.ide.starter/README.md) |
| **`@ParameterizedTest`** splitMode / produit | Montre la maîtrise du framework | Comme `UiTestWithDriver` |
| **CI GitHub Actions** | Professionnel | Les tests UI lancent un IDE réel : souvent **runner lourd**, parfois **self-hosted** ou service avec affichage ; au minimum un workflow qui **compile** les tests + doc « exécution locale » |
| **Artifact upload** en échec (logs/screenshots du starter) | Debug pour mentors | Si le starter expose des chemins d’artifacts, les mentionner dans le README |
| **Dependabot** (Gradle) | Maintenance | Renovate/Dependabot sur le repo |

## Ordre d’exécution recommandé

```mermaid
flowchart LR
  bootstrap[Bootstrap Gradle + deps]
  fixture[Projet GitHub + TestCase]
  test[Scénario Driver Settings]
  polish[README LICENSE gitignore]
  extra[Option CI parametres]
  bootstrap --> fixture --> test --> polish --> extra
```

## Risque principal à anticiper

La partie **Settings → arbre → checkbox** est le seul point non trivialement copiable-collable depuis `UiTestWithDriver` : prévoir **1 à 2 itérations** avec l’IDE réel pour identifier les bons composants driver (ou une commande `%action` du [performance testing plugin](https://github.com/JetBrains/intellij-community/tree/master/plugins/performanceTesting) si un couloir plus stable existe pour cette page). Documenter dans le README la build IDE testée si tu varies les versions.

## Critères d’acceptation (checklist consigne)

- IDE JetBrains lancé via le Starter.
- Projet public cloné / ouvert comme fixture.
- Chemin UI complet jusqu’à l’option **Create changelists automatically**, vérification cochée, **OK**.
- Dépôt **public** GitHub prêt à être partagé.

## Checklist de suivi (tâches)

- [x] Créer build Gradle + `testSrc` en calquant `intellij.tools.ide.starter.examples` (versions, deps starter / junit5 / driver)
- [x] Choisir `GitHubProject` public + commit hash ; décider IU + `LICENSE_KEY` vs IC
- [ ] Implémenter `runIdeWithDriver` : Settings → VCS → Changelists → checkbox → assert → OK
- [ ] README complet, LICENSE, `.gitignore` ; remplacer le README placeholder
- [ ] (Optionnel) Paramétrisation, pinning IDE, ktlint/detekt, workflow CI compile ou UI selon faisabilité
