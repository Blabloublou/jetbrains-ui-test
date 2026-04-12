package com.jetbrains.ui.changelists

import com.intellij.ide.starter.ide.IDETestContext
import com.intellij.ide.starter.junit5.hyphenateWithClass
import com.intellij.ide.starter.runner.CurrentTestMethod
import com.intellij.ide.starter.runner.Starter
import com.intellij.ide.starter.sdk.JdkDownloaderFacade.jdk21
import com.jetbrains.ui.changelists.data.IdeTestTarget
import com.jetbrains.ui.changelists.data.TestCases

fun prepareIdeContext(target: IdeTestTarget): IDETestContext {
  val testCase = when (target) {
    IdeTestTarget.IC -> TestCases.IC.MavenSimpleApp.useRelease()
    IdeTestTarget.PY -> TestCases.PY.PublicApis.useRelease()
  }
  var context = Starter.newContext(
    CurrentTestMethod.hyphenateWithClass(),
    testCase,
  )
  if (target == IdeTestTarget.IC) {
    context = context.setupSdk(jdk21.toSdk())
  }
  return context
    .useOldUIInTests()
    .applyVMOptionsPatch {
      addSystemProperty("user.language", "en")
      addSystemProperty("user.country", "US")
    }
    .prepareProjectCleanImport()
}
