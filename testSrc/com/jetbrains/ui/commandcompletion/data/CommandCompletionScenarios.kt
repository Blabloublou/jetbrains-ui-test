package com.jetbrains.ui.commandcompletion.data

/** Regression expectation: fragmented partial application needs more than one undo to clean up. */
const val MIN_UNDOS_EXPECTING_FRAGMENTATION = 2

/**
 * Scenarios aligned with [Blabloublou/Command-Completion-Lab](https://github.com/Blabloublou/Command-Completion-Lab).
 */
enum class CommandCompletionScenario(
  val matrixId: String,
  val caseId: String,
  val relatedBug: String?,
  val filePath: String,
  val caretAnchor: String,
  val objective: String,
) {

  /** Bug #1: Escape during AI Javadoc generation → document state often needs several undos to restore. */
  CC_BUG01_JAVADOC_ESCAPE(
    matrixId = "CC-BUG01",
    caseId = "TC-BUG01",
    relatedBug = "Javadoc AI + Escape during generation / undo fragmentation",
    filePath = "src/main/java/com/example/lab/JavadocGenerationStress.java",
    caretAnchor = "invokeForDocumentationStress",
    objective = ".. → Write Javadoc → Escape spam while generating → expect ≥${MIN_UNDOS_EXPECTING_FRAGMENTATION} undos to baseline.",
  ),
  ;
}
