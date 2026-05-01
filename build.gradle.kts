plugins {
  kotlin("jvm") version "2.3.0"
}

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

  testLogging {
    events("passed", "skipped", "failed", "standardOut", "standardError")
  }
}
