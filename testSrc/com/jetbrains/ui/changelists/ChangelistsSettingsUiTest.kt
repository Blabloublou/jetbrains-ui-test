package com.jetbrains.ui.changelists

import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.elements.checkBoxWithName
import com.intellij.driver.sdk.ui.components.elements.waitSelected
import com.intellij.driver.sdk.ui.components.settings.settingsDialog
import com.intellij.ide.starter.driver.engine.runIdeWithDriver
import com.jetbrains.ui.changelists.data.IdeTestTarget
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.util.concurrent.TimeUnit
import java.util.stream.Stream
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class ChangelistsSettingsUiTest {

  @ParameterizedTest(name = "{0}")
  @MethodSource("ideTargets")
  @Timeout(value = 45, unit = TimeUnit.MINUTES)
  fun createChangelistsAutomaticallyPersistsAfterOk(ide: IdeTestTarget) {
    val importQuietTimeout = 22.minutes
    val ideProcessTimeout = 38.minutes

    val testContext = prepareIdeContext(ide)

    testContext.runIdeWithDriver(runTimeout = ideProcessTimeout).useDriverAndCloseIde {
      ideFrame {
        when (ide) {
          IdeTestTarget.PY -> waitForIndicatorsAndEnsureFocused(importQuietTimeout)
          IdeTestTarget.IC -> waitForIndicators(importQuietTimeout)
        }
        openSettingsDialog()
        settingsDialog {
          openTreeSettingsSection("Version Control", "Changelists")
          val autoChangelistsCheckbox = checkBoxWithName(AUTO_CHANGELISTS_CHECKBOX)
          autoChangelistsCheckbox.waitFound()
          autoChangelistsCheckbox.check()
          autoChangelistsCheckbox.waitSelected(true)
          okButton.click()
        }
        when (ide) {
          IdeTestTarget.PY -> waitForIndicatorsAndEnsureFocused(30.seconds)
          IdeTestTarget.IC -> waitForIndicators(30.seconds)
        }
        openSettingsDialog()
        settingsDialog {
          openTreeSettingsSection("Version Control", "Changelists")
          val autoChangelistsCheckbox = checkBoxWithName(AUTO_CHANGELISTS_CHECKBOX)
          autoChangelistsCheckbox.waitFound()
          autoChangelistsCheckbox.waitSelected(true)
          okButton.click()
        }
      }
    }
  }

  private companion object {
    private const val AUTO_CHANGELISTS_CHECKBOX = "Create changelists automatically"

    @JvmStatic
    fun ideTargets(): Stream<IdeTestTarget> = IdeTestTarget.activeForTests().stream()
  }
}
