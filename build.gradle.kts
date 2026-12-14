import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("xyz.jpenilla.run-paper") version "3.1.0"
    java
    id("io.izzel.taboolib") version "3.0.4"
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
}

val frameworkVersion = "6.5.0-3d05d45"

taboolib {
    env {
        install(BukkitUI)
        install(Bukkit)
        install(Basic)
        install(BukkitHook)
        install(Kether)
        install(JavaScript)
    }
    // 3.0.4 自动生成的描述符强制声明 Folia。插件只面向 Paper 1.21.4。
    generateDescriptor.set(false)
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
    implementation("ink.ptms.core:v12104:12104-minimize:mapped@jar")
    implementation("ink.ptms.core:v12104:12104-minimize:universal@jar")
    implementation("com.google.code.gson:gson:2.8.9")
    // Use the same terminal color detection as Paper. The server provides this library.
    compileOnly("net.kyori:ansi:1.1.1") { isTransitive = false }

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

    testImplementation("io.izzel.taboolib:basic-configuration:$frameworkVersion") { isTransitive = false }
    testImplementation("io.izzel.taboolib:common-platform-api:$frameworkVersion") { isTransitive = false }
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.yaml:snakeyaml:2.4")
    testImplementation("org.openjdk.nashorn:nashorn-core:15.4")
}

tasks.processResources {
    val pluginVersion = project.version.toString()
    inputs.property("pluginVersion", pluginVersion)
    filesMatching("plugin.yml") { expand("version" to pluginVersion) }
}

tasks.test {
    useJUnitPlatform()
    // 目录约束测试需要在只移动源码、字节码未变化时也重新运行。
    inputs.files(fileTree("src") { include("main/kotlin/**/*.kt", "test/kotlin/**/*.kt") })
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JVM_21)
        freeCompilerArgs.add("-jvm-default=enable")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

// 接入方只需 Bukkit 和纯 Java 契约。独立目录可避免把 API 包误装为服务端插件。
val apiJar = tasks.register<Jar>("apiJar") {
    group = "build"
    description = "Build the compile-only InterMenu API"
    archiveClassifier.set("api")
    destinationDirectory.set(layout.buildDirectory.dir("api"))
    from(tasks.compileJava.flatMap { it.destinationDirectory }) {
        include("github/rugeovo/intermenu/api/**")
    }
}

// 仅收录自己的运行包、接入 API 和文档。不要扫描服务器插件目录。
val distributionZip = tasks.register<Zip>("distributionZip") {
    group = "distribution"
    description = "Package the InterMenu plugin, API and installation guides for Paper 1.21.4"
    archiveClassifier.set("Paper-1.21.4")
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(tasks.jar.flatMap { it.archiveFile }) { into("plugins") }
    from(apiJar.flatMap { it.archiveFile }) { into("developer") }
    from("LICENSE", "THIRD_PARTY_NOTICES.md", "INSTALL.md")
    from("docs") {
        into("docs")
        include("architecture.md", "intermenu/zh/*.md", "intermenu/en/*.md")
    }
    from("examples/api-plugin") {
        into("examples/api-plugin")
        include("README.md", "src/main/**")
    }
    from("src/main/resources/defaults") {
        into("examples/menus")
        include("*/menus/**/*.yml", "*/functions/**/*.yml")
    }
}

tasks.assemble { dependsOn(distributionZip) }

tasks.test {
    inputs.file(apiJar.flatMap { it.archiveFile })
    systemProperty("intermenu.apiJar", apiJar.get().archiveFile.get().asFile.absolutePath)
}

// 使用独立编译路径验证接入方，禁止示例依赖实现类、Kotlin 或 TabooLib。
fun consumerPlugin(name: String, directory: String): TaskProvider<Jar> {
    val compile = tasks.register<JavaCompile>("compile${name}Java") {
        source("$directory/src/main/java")
        classpath = files(apiJar) + configurations.compileClasspath.get().filter { it.name.endsWith("-mapped.jar") }
        destinationDirectory.set(layout.buildDirectory.dir("classes/consumers/$name"))
    }
    return tasks.register<Jar>("${name}Jar") {
        archiveFileName.set("$name.jar")
        destinationDirectory.set(layout.buildDirectory.dir("consumers"))
        from(compile.flatMap { it.destinationDirectory })
        from("$directory/src/main/resources")
    }
}

val examplePlugin = consumerPlugin("InterMenuExample", "examples/api-plugin")
val apiProbe = consumerPlugin("InterMenuProbe", "e2e/api-probe")
tasks.check { dependsOn(examplePlugin, apiProbe) }

tasks.runServer {
    if (providers.gradleProperty("apiTest").isPresent) {
        pluginJars.from(tasks.jar, examplePlugin, apiProbe)
    }
    minecraftVersion("1.21.4")
    val lab = layout.buildDirectory.dir("field-paper-1.21.4").get().asFile
    runDirectory(lab)
    serverJar(lab.resolve("paper-1.21.4-232.jar"))
    standardInput = System.`in`
    jvmArgs("-Xms512m", "-Xmx3072m", "-XX:ActiveProcessorCount=4", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8")
}
