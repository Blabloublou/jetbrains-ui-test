package com.jetbrains.ui.commandcompletion

import com.intellij.driver.client.Driver
import com.intellij.driver.sdk.invokeAction
import com.intellij.driver.sdk.openFile
import com.intellij.driver.sdk.ui.components.UiComponent.Companion.waitFound
import com.intellij.driver.sdk.ui.components.common.IdeaFrameUI
import com.intellij.driver.sdk.ui.components.common.JEditorUiComponent
import com.intellij.driver.sdk.ui.components.common.codeEditor
import com.intellij.driver.sdk.ui.components.common.editor.completionList
import com.intellij.driver.sdk.ui.components.common.editorTabs
import com.intellij.driver.sdk.ui.components.common.ideFrame
import com.intellij.driver.sdk.ui.components.elements.checkBoxWithName
import com.intellij.driver.sdk.ui.components.elements.waitSelected
import com.intellij.driver.sdk.ui.components.settings.settingsDialog
import com.intellij.ide.starter.driver.engine.runIdeWithDriver
import com.intellij.ide.starter.ide.IDETestContext
import com.intellij.driver.sdk.waitFor
import com.jetbrains.ui.commandcompletion.data.CommandCompletionScenario
import com.jetbrains.ui.commandcompletion.data.MIN_UNDOS_EXPECTING_FRAGMENTATION
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val COMMAND_COMPLETION_DELAY_BETWEEN_DOTS_MS = 5000L

private const val UNDO_ACTION_ID = "\$Undo"

private const val JAVADOC_BUG_AFTER_DOUBLE_DOT_MS = 2_000L

private const val JAVADOC_BUG_LOOKUP_SPEEDSEARCH = "write"

private fun javadocBugSpeedSearchKeystrokes(): String =
  System.getenv("COMMAND_COMPLETION_SPEED_SEARCH_KEYS")?.trim()?.takeIf { it.isNotEmpty() }
    ?: JAVADOC_BUG_LOOKUP_SPEEDSEARCH

private const val JAVADOC_BUG_BEFORE_LOOKUP_ENTER_MS = 2_000L

private const val JAVADOC_BUG_ESCAPE_AFTER_START_MS = 2_500L
private const val JAVADOC_BUG_ESCAPE_PRESS_COUNT = 8
private const val JAVADOC_BUG_ESCAPE_GAP_MS = 150L
private const val JAVADOC_BUG_DOC_STABLE_MS = 12_000L
private val JAVADOC_BUG_STABLE_WAIT_TIMEOUT = 8.minutes
private const val JAVADOC_BUG_MAX_UNDO = 150
private const val JAVADOC_BUG_UNDO_GAP_MS = 200L

fun IDETestContext.runCommandCompletionScenarios(
  scenarios: List<CommandCompletionScenario>,
  importQuietTimeout: Duration = 22.minutes,
  ideProcessTimeout: Duration = 38.minutes,
) {
  require(scenarios.isNotEmpty()) { "scenarios must not be empty" }
  runIdeWithDriver(runTimeout = ideProcessTimeout).useDriverAndCloseIde {
    val driver = this
    ideFrame {
      waitForIndicators(importQuietTimeout)
      ensureCodeCompletionSettingsEnabled()
      waitForIndicators()
      for (scenario in scenarios) {
        runJavadocEscapeUndoBugScenario(driver, scenario)
      }
    }
  }
}

private fun IdeaFrameUI.runJavadocEscapeUndoBugScenario(driver: Driver, scenario: CommandCompletionScenario) {
  println("Running ${scenario.matrixId} (Javadoc + Escape undo bug) on ${scenario.filePath} @ '${scenario.caretAnchor}'")

  runCatching { driver.invokeAction("EditorEscape", now = false) }
  driver.openFile(scenario.filePath)
  val editorTab = scenario.filePath.substringAfterLast('/')
  waitForIndicators(45.seconds)
  waitFor(
    timeout = 3.minutes,
    interval = 500.milliseconds,
    errorMessage = {
      focusEditorTabForFile(editorTab)
      "Editor for '$editorTab' never showed anchor '${scenario.caretAnchor}'."
    },
  ) {
    focusEditorTabForFile(editorTab)
    val ed = codeEditor()
    val hasAnchor = ed.fullDocumentContainsAnchor(scenario.caretAnchor)
    if (hasAnchor) {
      runCatching { ed.scrollToCaret() }
    }
    hasAnchor
  }
  runCatching { waitForIndicators(6.minutes) }

  val editor = codeEditor()
  with(editor) {
    click()
    runCatching { expandAllFoldings() }
    moveCaretAfterMethodNameBeforeParen(scenario.caretAnchor)
    scrollToCaret()
    Thread.sleep(750L)
  }
  val baseline = editor.interact { getDocument().getText() }

  with(editor) {
    typeCommandCompletionDoubleDot()
  }
  runCatching {
    waitFor(
      timeout = 35.seconds,
      interval = 35.milliseconds,
      errorMessage = { "Command completion lookup not detected after '..' for ${scenario.matrixId}" },
    ) {
      completionLookupPresentNow()
    }
  }.getOrElse { e ->
    error("Command completion lookup did not open for ${scenario.matrixId}: ${e.message}")
  }

  Thread.sleep(JAVADOC_BUG_AFTER_DOUBLE_DOT_MS)
  applyCompletionLookupSpeedSearchFilter()
  Thread.sleep(JAVADOC_BUG_BEFORE_LOOKUP_ENTER_MS)
  with(editor) {
    keyboard { enter() }
  }

  Thread.sleep(JAVADOC_BUG_ESCAPE_AFTER_START_MS)
  repeat(JAVADOC_BUG_ESCAPE_PRESS_COUNT) {
    runCatching { driver.invokeAction("EditorEscape", now = false) }
    Thread.sleep(JAVADOC_BUG_ESCAPE_GAP_MS)
  }

  waitForIndicators(8.minutes)
  val stabilized = waitForDocumentStable(JAVADOC_BUG_DOC_STABLE_MS, JAVADOC_BUG_STABLE_WAIT_TIMEOUT)
  check(stabilized) { "${scenario.matrixId}: document never became stable after Javadoc action (Ai may be disabled or timed out)." }

  val postAction = codeEditor().interact { getDocument().getText() }
  check(postAction != baseline) {
    "${scenario.matrixId}: document unchanged after Enter on the lookup item — not testing undo of a real edit."
  }
  check(javadocBlockCommentOpenings(postAction) > javadocBlockCommentOpenings(baseline)) {
    "${scenario.matrixId}: expected a new Javadoc block comment (opening slash-star-star) after Write Javadoc; " +
      "buffer changed but not like a doc comment — lookup may have run a different “write” action."
  }

  var undoCount = 0
  var current = codeEditor().interact { getDocument().getText() }
  while (current != baseline && undoCount < JAVADOC_BUG_MAX_UNDO) {
    driver.performUndo()
    undoCount++
    Thread.sleep(JAVADOC_BUG_UNDO_GAP_MS)
    current = codeEditor().interact { getDocument().getText() }
  }
  check(current == baseline) {
    "${scenario.matrixId}: could not restore baseline after $undoCount undo(s)."
  }
  check(undoCount >= MIN_UNDOS_EXPECTING_FRAGMENTATION) {
    "${scenario.matrixId}: expected ≥ $MIN_UNDOS_EXPECTING_FRAGMENTATION undos to baseline (bug signal), got $undoCount."
  }
  println("${scenario.matrixId}: baseline restored after $undoCount undos (threshold $MIN_UNDOS_EXPECTING_FRAGMENTATION).")
  runCatching { driver.invokeAction("EditorEscape") }
}

private fun IdeaFrameUI.applyCompletionLookupSpeedSearchFilter() {
  val keys = javadocBugSpeedSearchKeystrokes()
  println(
    "CC-BUG: speed-search keys '$keys' (visible filter should be '${JAVADOC_BUG_LOOKUP_SPEEDSEARCH}'; " +
      "override layout via COMMAND_COMPLETION_SPEED_SEARCH_KEYS)",
  )
  with(codeEditor()) {
    keyboard { typeText(keys, delayBetweenCharsInMs = 75) }
  }
  Thread.sleep(400)
}

private fun Driver.performUndo() {
  invokeAction(UNDO_ACTION_ID, now = false)
}

private fun IdeaFrameUI.waitForDocumentStable(stableForMs: Long, maxWait: Duration): Boolean {
  val deadline = System.currentTimeMillis() + maxWait.inWholeMilliseconds
  var last = codeEditor().interact { getDocument().getText() }
  var stableSince = System.currentTimeMillis()
  while (System.currentTimeMillis() < deadline) {
    Thread.sleep(500)
    val cur = codeEditor().interact { getDocument().getText() }
    val now = System.currentTimeMillis()
    if (cur == last) {
      if (now - stableSince >= stableForMs) return true
    } else {
      last = cur
      stableSince = now
    }
  }
  return false
}

private fun javadocBlockCommentOpenings(text: String): Int = Regex("/\\*\\*").findAll(text).count()

private fun editorTextContainsAnchor(documentText: String, anchor: String): Boolean {
  if (documentText.contains(anchor)) return true
  val collapse: (String) -> String = { Regex("\\s+").replace(it, " ") }
  return collapse(documentText).contains(collapse(anchor))
}

private fun JEditorUiComponent.fullDocumentContainsAnchor(anchor: String): Boolean =
  interact {
    editorTextContainsAnchor(getDocument().getText(), anchor)
  }

private fun IdeaFrameUI.completionLookupXPathCandidates(): List<String> =
  listOf(
    "//div[@class='HeavyWeightWindow']//div[@class='LookupList']",
    "//div[contains(@class,'HeavyWeightWindow')]//div[contains(@class,'LookupList')]",
    "//div[@class='LookupList']",
    "//div[contains(@class,'LookupList')]",
    "//*[contains(@class,'LookupList')]",
    "//*[contains(@class,'LookupElement')]",
  )

private fun IdeaFrameUI.completionLookupPresentNow(): Boolean =
  completionLookupXPathCandidates().any { xpath ->
    runCatching {
      completionList(xpath) { }
    }.isSuccess
  }

private fun IdeaFrameUI.focusEditorTabForFile(shortFileName: String) {
  val activated =
    runCatching {
      editorTabs { clickTab(shortFileName) }
      Unit
    }.isSuccess ||
      runCatching {
        editorTabs { tab(shortFileName, fullMatch = false).click() }
        Unit
      }.isSuccess ||
      runCatching {
        editorTabsManager.getAllEditorTabsThatHaveFileOpened(shortFileName).firstOrNull()
          ?.editorTabsUiComponent
          ?.tab(shortFileName, fullMatch = false)
          ?.click()
        Unit
      }.isSuccess
  if (!activated) {
    println("WARN: could not activate editor tab '$shortFileName'; relying on openFile / default editor")
  }
}

private fun JEditorUiComponent.moveCaretAfterMethodNameBeforeParen(methodName: String) {
  interact {
    val docText = getDocument().getText()
    val needle = "$methodName("
    val idx = docText.indexOf(needle)
    check(idx >= 0) { "Method '$methodName(' not found in document (lab must declare ${methodName}(…) on one line)." }
    getCaretModel().moveToOffset(idx + methodName.length)
  }
}

private fun JEditorUiComponent.typeCommandCompletionDoubleDot(
  delayBetweenDotsMs: Long = COMMAND_COMPLETION_DELAY_BETWEEN_DOTS_MS,
) {
  keyboard {
    typeText(".", delayBetweenCharsInMs = 100)
  }
  Thread.sleep(delayBetweenDotsMs)
  keyboard {
    typeText(".", delayBetweenCharsInMs = 100)
  }
}

private fun com.intellij.driver.sdk.ui.components.common.IdeaFrameUI.ensureCodeCompletionSettingsEnabled() {
  openSettingsDialog()
  settingsDialog {
    runCatching {
      openTreeSettingsSection("Editor", "General", "Code Completion", "Popup")
    }.recoverCatching {
      openTreeSettingsSection("Editor", "General", "Code Completion")
    }.getOrThrow()

    fun checkBoxChecked(labelCandidates: List<String>, settingDescription: String) {
      val checkbox = labelCandidates.firstNotNullOfOrNull { label ->
        runCatching {
          checkBoxWithName(label).also { it.waitFound(30.seconds) }
        }.getOrNull()
      } ?: error(
        "Could not find checkbox ($settingDescription). Tried labels: ${labelCandidates.joinToString()}",
      )
      checkbox.check()
      checkbox.waitSelected(true)
    }

    checkBoxChecked(listOf("Enable command completion"), "Enable command completion")
    runCatching {
      val cb = checkBoxWithName("Show command completion as a separate group")
      cb.waitFound(8.seconds)
      cb.check()
      cb.waitSelected(true)
    }.onFailure {
      println("WARN: optional CC grouping checkbox not applied (${it.message})")
    }
    checkBoxChecked(
      listOf(
        "Show suggestions as you type",
        "Show suggestions while typing",
      ),
      "Show suggestions as you type",
    )
    okButton.click()
  }
  dismissStaleModalsAfterSettings()
}

private fun IdeaFrameUI.dismissStaleModalsAfterSettings() {
  repeat(6) {
    runCatching { driver.invokeAction("EditorEscape", now = false) }
    Thread.sleep(200L)
  }
  waitForIndicators(45.seconds)
}
