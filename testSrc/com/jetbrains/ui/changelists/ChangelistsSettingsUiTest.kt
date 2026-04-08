package com.jetbrains.ui.changelists

import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.elements.checkBoxWithName
import com.intellij.driver.sdk.ui.components.elements.waitSelected
import com.intellij.driver.sdk.ui.components.settings.settingsDialog
import com.intellij.ide.starter.driver.engine.runIdeWithDriver
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes

class ChangelistsSettingsUiTest {

  /**
   * Aligné sur les exemples `intellij-ide-starter` : import → `waitForIndicators` → `openSettingsDialog()` →
   * `settingsDialog` (JDialog « Settings », arbre « Settings categories »).
   * On n’utilise pas `waitForIndicatorsAndEnsureFocused` : `ensureFocused`/`toFront` appellent un `SmoothRobot.click` dont
   * la signature côté IDE peut ne pas correspondre au `driver-sdk` quand le binaire IC résolu (releases) n’est pas la même base que les jars du starter.
   * Éviter `skipIndicesInitialization` / `allowSkippingFullScanning` : le panneau Settings peut rester vide pour le driver.
   *
   * **JDK / Gradle** : le dépôt importé utilise le wrapper **Gradle 7.3.3**, incompatible avec un JDK **21** pour
   * *exécuter* Gradle — la sync reste alors bloquée et `waitForIndicators` time-out. On évite `setupSdk()` (plafond ~3 min)
   * et on fixe `org.gradle.java.home` vers un **JDK 17** : env **`JAVA_GRADLE_SYNC_HOME`**, sinon `/opt/java17-for-gradle`
   * (chemin optionnel Linux), sinon détection **macOS** (`/usr/libexec/java_home -v 17`), sinon chemins Linux usuels — sinon exception explicite.
   * Le dépôt **gradle-simple** n’a pas de `settings.gradle` : sans nom de projet explicite, la sync Gradle IC peut
   * journaliser `Missing ExternalProject for :` ; on ajoute donc un `settings.gradle` minimal **après** le clean Git.
   *
   * **RAM / JCEF** : JCEF (aperçu Markdown de `README.md`) fait exploser la mémoire → **SIGKILL 137**. On supprime
   * `README.md` dans la copie de projet et `ide.browser.jcef.enabled=false` : le scénario Settings / VCS est **Swing** uniquement.
   */
  @Test
  @Timeout(value = 45, unit = TimeUnit.MINUTES)
  fun createChangelistsAutomaticallyStaysCheckedUntilOk() {
    val importQuietTimeout = 22.minutes
    val ideProcessTimeout = 38.minutes

    val testContext = prepareGradleSimpleImportedContext()

    testContext.runIdeWithDriver(runTimeout = ideProcessTimeout).useDriverAndCloseIde {
      ideFrame {
        waitForIndicators(importQuietTimeout)
        openSettingsDialog()
        settingsDialog {
          openTreeSettingsSection("Version Control", "Changelists")
          val autoChangelistsCheckbox = checkBoxWithName("Create changelists automatically")
          autoChangelistsCheckbox.waitFound()
          autoChangelistsCheckbox.check()
          autoChangelistsCheckbox.waitSelected(true)
          okButton.click()
        }
      }
    }
  }
}
