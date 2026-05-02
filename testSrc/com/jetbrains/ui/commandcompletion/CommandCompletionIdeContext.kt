package com.jetbrains.ui.commandcompletion

import com.intellij.ide.starter.ide.IDETestContext
import com.intellij.ide.starter.junit5.hyphenateWithClass
import com.intellij.ide.starter.plugins.PluginInstalledState
import com.intellij.ide.starter.runner.CurrentTestMethod
import com.intellij.ide.starter.runner.Starter
import com.intellij.ide.starter.sdk.JdkDownloaderFacade.jdk21
import com.jetbrains.ui.commandcompletion.data.CommandCompletionCases

private const val COMMAND_COMPLETION_IU_RELEASE = "2026.1.1"

private val aiAssistantPluginIds = arrayOf(
  "com.intellij.ml.llm",
  "com.jetbrains.intellij.ml.llm",
)

fun prepareCommandCompletionIdeContext(): IDETestContext {
  var context = Starter.newContext(
    CurrentTestMethod.hyphenateWithClass(),
    CommandCompletionCases.LabProject.useRelease(COMMAND_COMPLETION_IU_RELEASE),
  )
  context = context.setupSdk(jdk21.toSdk())
  System.getenv("LICENSE_KEY")?.trim()?.takeIf { it.isNotEmpty() }?.let { key ->
    context = context.setLicense(key)
  }
  context = context
    .doNotDisablePaidPluginsOnStartup()
    .setThirdPartyPluginsAllowed(true)
    .apply {
      with(pluginConfigurator) {
        val primaryId = aiAssistantPluginIds.first()
        if (getPluginInstalledState(primaryId) == PluginInstalledState.NOT_INSTALLED) {
          installPluginFromPluginManager(primaryId, ide)
        }
        enablePlugins(*aiAssistantPluginIds)
      }
    }
  return context
    .useOldUIInTests()
    .applyVMOptionsPatch {
      addSystemProperty("user.language", "en")
      addSystemProperty("user.country", "US")
    }
    .prepareProjectCleanImport()
}
