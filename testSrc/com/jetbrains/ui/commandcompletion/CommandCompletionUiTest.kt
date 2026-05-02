package com.jetbrains.ui.commandcompletion

import com.jetbrains.ui.commandcompletion.data.CommandCompletionScenario
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes

@Tag("command-completion")
class CommandCompletionUiTest {

  @Test
  @Timeout(value = 45, unit = TimeUnit.MINUTES)
  fun javadocAiEscapeDuringGeneration_requiresMultipleUndosToRestoreBaseline() {
    val importQuietTimeout = 22.minutes
    val ideProcessTimeout = 38.minutes
    val testContext = prepareCommandCompletionIdeContext()
    testContext.runCommandCompletionScenarios(
      scenarios = CommandCompletionScenario.entries.toList(),
      importQuietTimeout = importQuietTimeout,
      ideProcessTimeout = ideProcessTimeout,
    )
  }
}
