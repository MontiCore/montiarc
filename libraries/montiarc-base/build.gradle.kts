/* (c) https://github.com/MontiCore/monticore */

plugins {
  id("montiarc.build.java-library")
  id("cd2pojo")
  id("montiarc-jsim")
  id("class2mc")
}

sourceSets {
  main {
    cd2pojo {
      setSrcDirs(setOf("$projectDir/main/cd2pojo"))
    }
    montiarc {
      setSrcDirs(setOf("$projectDir/main/montiarc"))
    }
  }
  test {
    cd2pojo {
      setSrcDirs(setOf("$projectDir/test/cd2pojo"))
    }
    montiarc {
      setSrcDirs(setOf("$projectDir/test/montiarc"))
    }
  }
}

// The MontiArc plugin always adds montiarc-base as a dependency to the montiarc configuration.
// We want to avoid this for the montiarc-base project itself.
// Therefore, we add an exclusion rule.
// It also adds maunit, which itself depends on montiarc-base. Hence, only the tests may use it.
// An exclusion rule would be inherited by the test configurations, so we remove the dependency instead.
configurations.named("montiarc") {
  exclude(group = "montiarc.libraries", module = "montiarc-base")
  withDependencies { removeIf { it.group == "montiarc.libraries" && it.name == "maunit" } }
}

dependencies {
  testImplementation(libs.guava)
  testImplementation(libs.janino)
  testImplementation(project(":libraries:simulator-test-rte"))
}
