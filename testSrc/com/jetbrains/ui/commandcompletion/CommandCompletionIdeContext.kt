package com.jetbrains.ui.commandcompletion

import com.intellij.ide.starter.ide.IDETestContext
import com.intellij.ide.starter.junit5.hyphenateWithClass
import com.intellij.ide.starter.runner.CurrentTestMethod
import com.intellij.ide.starter.runner.Starter
import com.intellij.ide.starter.sdk.JdkDownloaderFacade.jdk21
import com.jetbrains.ui.commandcompletion.data.CommandCompletionCases

fun prepareCommandCompletionIdeContext(): IDETestContext {
  var context = Starter.newContext(
    CurrentTestMethod.hyphenateWithClass(),
    CommandCompletionCases.LabProject.useRelease(),
  )
  context = context.setupSdk(jdk21.toSdk())
  return context
    .useOldUIInTests()
    .applyVMOptionsPatch {
      addSystemProperty("user.language", "en")
      addSystemProperty("user.country", "US")
    }
    .prepareProjectCleanImport()
}
