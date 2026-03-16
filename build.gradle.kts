import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile


plugins {
    java
    id("io.izzel.taboolib") version "2.0.27"
    id("org.jetbrains.kotlin.jvm") version "2.2.0"
}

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
        dependencies{
            name("CraftEngine").with("bukkit").optional(true)
            name("MythicMobs").with("bukkit").optional(true)
            name("MMOItems").with("bukkit").optional(true)
            name("ItemsAdder").with("bukkit").optional(true)
            name("Oraxen").with("bukkit").optional(true)
        }

    }
    version { taboolib = "6.2.4-99fb800" }

}

repositories {
    mavenCentral()
    // itemadder 库
    maven {
        url = uri("https://maven.devs.beer/")
        name = "matteodev"
    }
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
    compileOnly("dev.lone:api-itemsadder:4.0.10")

    // MMOItems 依赖库
    compileOnly("net.Indyuce:MMOItems-API:6.9.5-SNAPSHOT") {
        isTransitive = true
    }
    compileOnly("io.lumine:Mythic-Dist:5.6.1")

    // oraxen 依赖库
    compileOnly("io.th0rgal:oraxen:1.207.0")


    compileOnly("org.openjdk.nashorn:nashorn-core:15.4")
    compileOnly(kotlin("stdlib"))
    compileOnly(fileTree("libs"))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JVM_1_8)
        freeCompilerArgs.add("-Xjvm-default=all")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}