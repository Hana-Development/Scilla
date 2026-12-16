plugins {
    id("java-library")
    id("org.hanayori.aster") version "1.0.0" apply false
    id("com.gradleup.shadow") version "9.6.1" apply false
    id("io.freefair.lombok") version "9.8.3" apply false
}

allprojects {
    repositories {
        mavenCentral()
        maven("https://repo.hanayori.org/releases")
        maven("https://oss.sonatype.org/content/repositories/snapshots/")
        maven("https://repo.codemc.io/repository/maven-public/")
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

subprojects {
    pluginManager.apply("java-library")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }
}
