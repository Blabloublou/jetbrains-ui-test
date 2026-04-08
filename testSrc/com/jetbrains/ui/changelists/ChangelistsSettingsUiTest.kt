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

  /** Tâche #1 : projet public [jitpack/gradle-simple], UI EN, puis Settings → VCS → Changelists (voir fixture). */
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
