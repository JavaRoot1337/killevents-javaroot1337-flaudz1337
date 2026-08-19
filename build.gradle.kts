plugins {
    java
    id("com.gradleup.shadow") version "9.2.2"
}

group = "ru.javaroot"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.rosewooddev.io/repository/public/")
}

dependencies {
    compileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly("net.luckperms:api:5.5")
    compileOnly("org.black_ixx:playerpoints:3.2.0")

    implementation("net.kyori:adventure-text-minimessage:4.19.0")
    implementation("net.kyori:adventure-text-serializer-legacy:4.19.0")
    implementation("org.xerial:sqlite-jdbc:3.46.1.0")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.3")
    testCompileOnly("com.destroystokyo.paper:paper-api:1.16.5-R0.1-SNAPSHOT")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

val pluginVersion = project.version.toString()

tasks.processResources {
    filesMatching("plugin.yml") {
        expand("version" to pluginVersion)
    }
}

tasks.jar {
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
    mergeServiceFiles()
    relocate("net.kyori", "ru.javaroot.killevent.libs.kyori")
    relocate("org.sqlite", "ru.javaroot.killevent.libs.sqlite")
    relocate("org.slf4j", "ru.javaroot.killevent.libs.slf4j")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
