package com.jetbrains.ui.commandcompletion.data

import com.intellij.ide.starter.ide.IdeProductProvider
import com.intellij.ide.starter.project.GitHubProject
import com.intellij.ide.starter.project.TestCaseTemplate

object CommandCompletionCases : TestCaseTemplate(IdeProductProvider.IC) {

  private const val PUBLIC_LAB_REPO = "Blabloublou/command-completion-lab"

  val LabProject = withProject(
    GitHubProject.fromGithub(
      branchName = "main",
      repoRelativeUrl = PUBLIC_LAB_REPO,
      commitHash = "",
      description = "command-completion-lab-github",
    ),
  )
}
