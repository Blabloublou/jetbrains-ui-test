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

sourceSets {
  test {
    resources {
      srcDir("resources")
    }
  }
}

dependencies {
  // IDE Starter / Driver stack
  testImplementation("com.jetbrains.intellij.tools:ide-starter-squashed:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-starter-junit5:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-metrics-collector-starter:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.tools:ide-starter-driver:LATEST-EAP-SNAPSHOT")
  testImplementation("com.jetbrains.intellij.driver:driver-sdk:LATEST-EAP-SNAPSHOT")

  val junitBom = platform("org.junit:junit-bom:5.13.4")
  testImplementation(junitBom)
  testImplementation("org.junit.jupiter:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
  // Enable JUnit 5 platform so JUnit Jupiter tests are discovered and executed
  useJUnitPlatform()

  testLogging {
    events("passed", "skipped", "failed", "standardOut", "standardError")
  }
}
