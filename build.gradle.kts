import java.io.File

plugins {
  kotlin("jvm") version "2.3.0"
}

fun parseDotEnv(file: File): Map<String, String> {
  if (!file.isFile) return emptyMap()
  return buildMap {
    file.useLines { lines ->
      lines.forEach { line ->
        val trimmed = line.trim()
        when {
          trimmed.isEmpty() || trimmed.startsWith("#") -> Unit
          else -> {
            val eq = trimmed.indexOf('=')
            if (eq <= 0) return@forEach
            val key = trimmed.substring(0, eq).trim()
            if (key.isEmpty()) return@forEach
            var value = trimmed.substring(eq + 1).trim()
            val quoted =
              (value.startsWith('"') && value.endsWith('"') && value.length >= 2) ||
                (value.startsWith('\'') && value.endsWith('\'') && value.length >= 2)
            if (quoted) value = value.substring(1, value.length - 1)
            put(key, value)
          }
        }
      }
    }
  }
}

private val dotEnv: Map<String, String> by lazy { parseDotEnv(rootProject.projectDir.resolve(".env")) }

repositories {
  mavenCentral()
  maven(url = "https://cache-redirector.jetbrains.com/intellij-dependencies")
  maven(url = "https://www.jetbrains.com/intellij-repository/releases")
  maven(url = "https://www.jetbrains.com/intellij-repository/snapshots")
  maven(url = "https://download.jetbrains.com/teamcity-repository")
  maven(url = "https://cache-redirector.jetbrains.com/packages.jetbrains.team/maven/p/grazi/grazie-platform-public")
}

kotlin {
  jvmToolchain(21)
  sourceSets {
    getByName("test").kotlin.srcDirs("testSrc")
  }
}

dependencies {
  testImplementation("com.jetbrains.intellij.tools:ide-starter-squashed:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-starter-junit5:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-metrics-collector:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-metrics-collector-starter:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-performance-testing-commands:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-starter-driver:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.driver:driver-client:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.driver:driver-sdk:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.driver:driver-model:LATEST-EAP-SNAPSHOT")

  val junitBom = platform("org.junit:junit-bom:5.12.2")
  testImplementation(junitBom)
  testImplementation("org.junit.jupiter:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
  dotEnv.forEach { (key, value) ->
    if (System.getenv(key).isNullOrEmpty()) {
      environment(key, value)
    }
  }
}

tasks.test {
  useJUnitPlatform()

  systemProperty(
    "changelists.ide",
    (findProperty("changelistsIde")?.toString() ?: "").trim(),
  )

  testLogging {
    events("passed", "skipped", "failed", "standardOut", "standardError")
  }
}

tasks.register<Test>("testCommandCompletion") {
  useJUnitPlatform {
    includeTags("command-completion")
  }
  outputs.upToDateWhen { false }

  testLogging {
    events("passed", "skipped", "failed", "standardOut", "standardError")
  }
}
