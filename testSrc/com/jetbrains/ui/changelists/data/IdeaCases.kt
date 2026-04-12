package com.jetbrains.ui.changelists.data

import com.intellij.ide.starter.ide.IdeProductProvider
import com.intellij.ide.starter.project.GitHubProject
import com.intellij.ide.starter.project.TestCaseTemplate

object IdeaCases : TestCaseTemplate(IdeProductProvider.IC) {

  val MavenSimpleApp = withProject(
    GitHubProject.fromGithub(
      branchName = "master",
      repoRelativeUrl = "jenkins-docs/simple-java-maven-app",
      commitHash = "331bfa1d864d553b1c154b777e3dbef3372dff4c",
    ),
  )
}
