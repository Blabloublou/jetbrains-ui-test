package com.jetbrains.ui.commandcompletion.data

enum class CommandCompletionScenario(
  val matrixId: String,
  val caseId: String,
  val relatedBug: String?,
  val filePath: String,
  val caretAnchor: String,
  val objective: String,
) {
  CC_L01(
    matrixId = "CC-L01",
    caseId = "TC-01",
    relatedBug = null,
    filePath = "src/main/java/com/example/commandcompletion/service/UserService.java",
    caretAnchor = "users.add",
    objective = "Context-aware completion in a simple method body.",
  );

  companion object {
    @JvmStatic
    fun scenarios(): List<CommandCompletionScenario> = entries.toList()
  }
}
