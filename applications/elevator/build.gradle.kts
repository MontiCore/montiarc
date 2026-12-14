/* (c) https://github.com/MontiCore/monticore */

plugins {
  id("montiarc.build.java-library")
  id("montiarc-jsim")
  id("cd2pojo")
  id("sd2arc")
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
    sd2arc {
      setSrcDirs(setOf("$projectDir/test/sd2arc"))
    }
  }
}

dependencies {
  implementation(libs.guava)
  implementation(libs.janino)
  implementation(seLibs.se.commons.logging)
  implementation(seLibs.se.commons.utilities)
}

tasks.compileCd2pojo {
  debugTask.set(false)
}

tasks.compileMontiarc {
  debugTask.set(false)
}
