plugins {
    id("java-library")
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

version = "1.0.0"

val sharedCore = providers.gradleProperty("waypointCoreDir").orElse("../../mods/WayPointMod/global-core")
sourceSets.main {
    java.srcDir(file(sharedCore.get()).resolve("src/main/java"))
}
val globalTest = sourceSets.create("globalTest") {
    java.srcDir(file(sharedCore.get()).resolve("src/test/java"))
    resources.srcDir(file(sharedCore.get()).resolve("src/test/resources"))
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

dependencies {
    compileOnly("com.google.code.gson:gson:2.13.2")
    add(globalTest.implementationConfigurationName, "com.google.code.gson:gson:2.13.2")
    compileOnly("io.papermc.paper:paper-api:26.2.build.135-stable")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

val testGlobalWaypoints = tasks.register<JavaExec>("testGlobalWaypoints") {
    dependsOn(tasks.named(globalTest.classesTaskName))
    classpath = globalTest.runtimeClasspath
    mainClass = "org.lmnx.gwp.CoreTest"
}

tasks.check { dependsOn(testGlobalWaypoints) }

tasks {
    runServer {
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion("26.2")
        jvmArgs("-Xms2G", "-Xmx2G")
    }

    processResources {
        val props = mapOf("version" to version)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}
