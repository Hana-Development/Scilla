import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("org.hanayori.aster")
    id("io.freefair.lombok")
    id("com.gradleup.shadow")
}

fun rootProperties(key: String) = rootProject.findProperty(key).toString()

group = rootProperties("group")
version = rootProperties("version")

repositories {
    maven("https://repo.extendedclip.com/releases/")
    maven("https://maven.maxhenkel.de/repository/public")
    maven("https://repo.lunarclient.dev")
    maven("https://libraries.minecraft.net/")
}

dependencies {
    implementation(project(":api"))
    implementation(project(":canvas"))

    // Aster modules (provided by the Aster server plugin at runtime)
    compileOnly("org.hanayori:aster-command")
    compileOnly("org.hanayori:aster-database")
    compileOnly("org.hanayori:aster-hologram")
    compileOnly("org.hanayori:aster-menu")
    compileOnly("org.hanayori:aster-nametag")
    compileOnly("org.hanayori:aster-scoreboard")
    compileOnly("org.hanayori:aster-tab")
    compileOnly("org.hanayori:aster-timer")

    // Paper dependency
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    // Simple Voice Chat dependency
    compileOnly("de.maxhenkel.voicechat:voicechat-api:2.6.27")
    // Chunky dependency
    compileOnly("org.popcraft:chunky-common:1.5.120")
    // LuckPerms dependency
    compileOnly("net.luckperms:api:5.5")
    // PlaceholderAPI dependency
    compileOnly("me.clip:placeholderapi:2.12.3")
    // Apollo dependency
    compileOnly("com.lunarclient:apollo-api:1.3.0")
    // Mojang Auth
    compileOnly("com.mojang:authlib:6.0.54")

    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.hanayori:aster-database")
    testImplementation("org.hanayori:aster-nametag")
    testImplementation("org.hanayori:aster-tab")
    testImplementation("io.papermc.paper:paper-api:26.3.build.+")
}

tasks {
    test {
        useJUnitPlatform()
    }
    processResources {
        val props = mapOf("version" to version)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }

    withType<ShadowJar> {
        archiveFileName.set("Scilla-${rootProperties("version")}.jar")
        archiveClassifier.set("plugin")
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        mergeServiceFiles()
        exclude("META-INF/maven/**")
    }
}
