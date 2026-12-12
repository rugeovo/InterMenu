import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("xyz.jpenilla.run-paper") version "3.1.0"
    java
    id("io.izzel.taboolib") version "3.0.4"
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

val frameworkVersion = "6.5.0-816d13a"

taboolib {
    env {
        install(BukkitUI)
        install(Bukkit)
        install(Basic)
        install(BukkitHook)
        install(Kether)
        install(JavaScript)
    }
    description {
        name = "InterMenu"
        contributors {
            name("ruge")
            name("Star_Xun")
        }
        dependencies {
            name("PlaceholderAPI").with("bukkit").optional(true)
            name("CraftEngine").with("bukkit").optional(true)
            name("MythicMobs").with("bukkit").optional(true)
            name("MMOItems").with("bukkit").optional(true)
            name("ItemsAdder").with("bukkit").optional(true)
            name("Oraxen").with("bukkit").optional(true)
        }
    }
    version {
        taboolib = frameworkVersion
        kotlin = "2.5.0"
    }
}

repositories {
    mavenCentral()
    // mm 系列
    maven {
        url = uri("https://nexus.phoenixdevt.fr/repository/maven-public/")
        name = "phoenix"
    }
    maven(url = "https://mvn.lumine.io/repository/maven-public/")

    // oraxen
    maven("https://repo.oraxen.com/releases")
}

dependencies {
    implementation("ink.ptms.core:v12111:12111:mapped@jar")
    implementation("ink.ptms.core:v12111:12111:universal@jar")
    implementation("com.google.code.gson:gson:2.8.9")

    // ItemsAdder 依赖库
    compileOnly("beer.devs:itemsadder-api:4.0.18-beta-10")

    // MMOItems 依赖库
    compileOnly("net.Indyuce:MMOItems-API:6.9.5-SNAPSHOT") {
        isTransitive = true
    }
    compileOnly("io.lumine:Mythic-Dist:5.6.1")

    // oraxen 依赖库
    compileOnly("io.th0rgal:oraxen:1.207.0")

    compileOnly(kotlin("stdlib"))
    compileOnly(fileTree("libs"))

    testImplementation("io.izzel.taboolib:basic-configuration:$frameworkVersion") { isTransitive = false }
    testImplementation("io.izzel.taboolib:common-platform-api:$frameworkVersion") { isTransitive = false }
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.yaml:snakeyaml:2.4")
    testImplementation("org.openjdk.nashorn:nashorn-core:15.4")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JVM_1_8)
        freeCompilerArgs.add("-jvm-default=enable")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.runServer {
    minecraftVersion("1.21.11")
    val lab = layout.buildDirectory.dir("field-paper").get().asFile
    runDirectory(lab)
    serverJar(lab.resolve("paper-1.21.11-130.jar"))
    standardInput = System.`in`
    jvmArgs("-Xms512m", "-Xmx3072m", "-XX:ActiveProcessorCount=4", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8")
}
