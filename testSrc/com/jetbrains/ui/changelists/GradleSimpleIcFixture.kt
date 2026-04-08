package com.jetbrains.ui.changelists

import com.intellij.ide.starter.ide.IDETestContext
import com.intellij.ide.starter.ide.IdeProductProvider
import com.intellij.ide.starter.junit5.hyphenateWithClass
import com.intellij.ide.starter.models.TestCase
import com.intellij.ide.starter.project.GitHubProject
import com.intellij.ide.starter.runner.CurrentTestMethod
import com.intellij.ide.starter.runner.Starter
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** IC en release, import [jitpack/gradle-simple] : JDK 17 pour Gradle 7.3.3, `settings.gradle` minimal, sans JCEF/README. */
fun prepareGradleSimpleImportedContext(): IDETestContext {
  val gradleJvmHome = resolveGradleSyncJvmHome()
  return Starter
    .newContext(
      CurrentTestMethod.hyphenateWithClass(),
      TestCase(IdeProductProvider.IC, GitHubProject.fromGithub(
        branchName = "master",
        repoRelativeUrl = "jitpack/gradle-simple.git",
        commitHash = "abbeb794eb3ae7d9926f5bd7de58477abcbaa906",
      )).useRelease(),
    )
    .useOldUIInTests()
    .applyVMOptionsPatch {
      addSystemProperty("user.language", "en")
      addSystemProperty("user.country", "US")
      addSystemProperty("ide.browser.jcef.enabled", "false")
    }
    .prepareProjectCleanImport()
    .also { ctx ->
      val home = ctx.resolvedProjectHome
      ensureMinimalSettingsGradle(home)
      ensureGradleUsesJvm(home, gradleJvmHome)
      removeReadmeToAvoidJcefOom(home)
    }
}

internal fun resolveGradleSyncJvmHome(): Path {
  System.getenv("JAVA_GRADLE_SYNC_HOME")?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
    val p = Path.of(raw).toAbsolutePath().normalize()
    check(isValidJdkHome(p)) {
      "JAVA_GRADLE_SYNC_HOME=$raw n'est pas un JDK valide (attendu : …/bin/java exécutable)."
    }
    return p
  }
  val dockerPath = Path.of("/opt/java17-for-gradle")
  if (isValidJdkHome(dockerPath)) return dockerPath.toAbsolutePath().normalize()

  macJvm17FromJavaHome()?.let { p ->
    if (isValidJdkHome(p)) return p.toAbsolutePath().normalize()
  }

  for (candidate in linuxJdk17Candidates()) {
    val p = Path.of(candidate)
    if (isValidJdkHome(p)) return p.toAbsolutePath().normalize()
  }

  error(
    "JDK 17 introuvable pour la sync Gradle (wrapper 7.3.3). Définis JAVA_GRADLE_SYNC_HOME vers la racine du JDK 17, " +
      "ou sous macOS installe un JDK 17 détectable par `/usr/libexec/java_home -v 17`, " +
      "ou sous Linux installe `openjdk-17-jdk` (chemins usuels essayés automatiquement).",
  )
}

private fun isValidJdkHome(p: Path): Boolean =
  Files.isDirectory(p) && Files.isRegularFile(p.resolve("bin/java")) && Files.isExecutable(p.resolve("bin/java"))

private fun macJvm17FromJavaHome(): Path? {
  if (!System.getProperty("os.name").lowercase().contains("mac")) return null
  return try {
    val proc = ProcessBuilder("/usr/libexec/java_home", "-v", "17")
      .redirectErrorStream(true)
      .start()
    val out = proc.inputStream.bufferedReader().readText().trim()
    val code = proc.waitFor()
    if (code == 0 && out.isNotEmpty()) Path.of(out) else null
  }
  catch (_: Throwable) {
    null
  }
}

private fun linuxJdk17Candidates(): List<String> = listOf(
  "/usr/lib/jvm/java-17-openjdk-amd64",
  "/usr/lib/jvm/java-17-openjdk-arm64",
  "/usr/lib/jvm/java-17-openjdk",
)

private fun ensureMinimalSettingsGradle(projectRoot: Path) {
  val settingsGradle = projectRoot.resolve("settings.gradle")
  if (!settingsGradle.exists()) {
    settingsGradle.writeText("rootProject.name = \"gradle-simple\"\n")
  }
}

private fun ensureGradleUsesJvm(projectRoot: Path, jdkHome: Path) {
  val gradleProperties = projectRoot.resolve("gradle.properties")
  val keysToRewrite = setOf(
    "org.gradle.java.home=",
    "org.gradle.jvmargs=",
    "org.gradle.daemon=",
  )
  val base = if (gradleProperties.exists()) {
    gradleProperties.readText()
      .lines()
      .filterNot { line ->
        val t = line.trimStart()
        keysToRewrite.any { key -> t.startsWith(key) }
      }
      .joinToString("\n")
      .trimEnd()
  }
  else {
    ""
  }
  val tail = """
    org.gradle.java.home=$jdkHome
    org.gradle.daemon=false
    org.gradle.jvmargs=-Xmx768m -XX:MaxMetaspaceSize=256m
  """.trimIndent() + "\n"
  val content = if (base.isEmpty()) tail else "$base\n$tail"
  gradleProperties.writeText(content)
}

private fun removeReadmeToAvoidJcefOom(projectRoot: Path) {
  projectRoot.resolve("README.md").deleteIfExists()
}
