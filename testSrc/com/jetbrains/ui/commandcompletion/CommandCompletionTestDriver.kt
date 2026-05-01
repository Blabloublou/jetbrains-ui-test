package com.jetbrains.ui.commandcompletion

import com.intellij.driver.sdk.invokeAction
import com.intellij.driver.sdk.invokeActionWithRetries
import com.intellij.driver.sdk.openFile
import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.codeEditor
import com.intellij.driver.sdk.ui.components.common.editor.completionList
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.elements.checkBoxWithName
import com.intellij.driver.sdk.ui.components.elements.waitSelected
import com.intellij.driver.sdk.ui.components.settings.settingsDialog
import com.intellij.ide.starter.driver.engine.runIdeWithDriver
import com.intellij.ide.starter.ide.IDETestContext
import com.jetbrains.ui.commandcompletion.data.CommandCompletionScenario
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Opens the lab file, moves the caret, invokes basic code completion, asserts the lookup list exists.
 */
fun IDETestContext.runCommandCompletionLookupScenario(
  scenario: CommandCompletionScenario,
  importQuietTimeout: Duration = 22.minutes,
  ideProcessTimeout: Duration = 38.minutes,
) {
  runCommandCompletionLookupScenarios(
    scenarios = listOf(scenario),
    importQuietTimeout = importQuietTimeout,
    ideProcessTimeout = ideProcessTimeout,
  )
}

/**
 * Runs all scenarios in a single IDE session to avoid repeated startup/import costs.
 */
fun IDETestContext.runCommandCompletionLookupScenarios(
  scenarios: List<CommandCompletionScenario>,
  importQuietTimeout: Duration = 22.minutes,
  ideProcessTimeout: Duration = 38.minutes,
) {
  require(scenarios.isNotEmpty()) { "scenarios must not be empty" }
  runIdeWithDriver(runTimeout = ideProcessTimeout).useDriverAndCloseIde {
    val drv = this
    ideFrame {
      waitForIndicators(importQuietTimeout)
      ensureCodeCompletionSettingsEnabled()
      waitForIndicators()
      for (scenario in scenarios) {
        println("Running ${scenario.matrixId} on ${scenario.filePath} @ '${scenario.caretAnchor}'")
        drv.openFile(scenario.filePath)
        codeEditor {
          click()
          moveCaretToText(scenario.caretAnchor)
        }
        var lookupOpened = false
        repeat(3) { attempt ->
          runCatching { drv.invokeActionWithRetries("CodeCompletion", maxAttempts = 3) }
          val found = runCatching {
            completionList {
              waitFound(15.seconds)
            }
          }.isSuccess
          if (found) {
            lookupOpened = true
            return@repeat
          }
          println("WARN: completion lookup not found for ${scenario.matrixId}, retry ${attempt + 1}/3")
          codeEditor {
            click()
          }
          Thread.sleep(500L * (attempt + 1))
        }
        check(lookupOpened) { "Completion lookup did not open for ${scenario.matrixId} (${scenario.filePath})" }
        runCatching { drv.invokeAction("EditorEscape") }
      }
    }
  }
}

private fun com.intellij.driver.sdk.ui.components.common.IdeaFrameUI.ensureCodeCompletionSettingsEnabled() {
  openSettingsDialog()
  settingsDialog {
    openTreeSettingsSection("Editor", "General", "Code Completion")

    val suggestionsCheckBoxLabelCandidates = listOf(
      "Show suggestions as you type",
      "Show suggestions while typing",
    )
    val suggestionsCheckbox = suggestionsCheckBoxLabelCandidates.firstNotNullOfOrNull { label ->
      runCatching {
        checkBoxWithName(label).also { it.waitFound() }
      }.getOrNull()
    } ?: error(
      "Could not find Code Completion toggle checkbox. Tried labels: " +
        suggestionsCheckBoxLabelCandidates.joinToString(),
    )

    suggestionsCheckbox.check()
    suggestionsCheckbox.waitSelected(true)
    okButton.click()
  }
}
