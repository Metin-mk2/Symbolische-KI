plugins {
    id("java")
    id("application")
    id("com.github.johnrengelman.shadow") version "7.1.2"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}
application {
    mainClass.set("Gameserver.JavaServerNew")  // Hauptklasse festlegen
}

dependencies {
    // Testing
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    // Apache POI für Excel-Verarbeitung
    testImplementation("org.apache.poi:poi-ooxml:5.2.3")

    // Gson, Lombok, org.json
    implementation("com.google.code.gson:gson:2.10.1")
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
    implementation("org.json:json:20250517")
    // https://mvnrepository.com/artifact/org.jfree/jfreechart
    implementation("org.jfree:jfreechart:1.5.0")
}

tasks.test {
    useJUnitPlatform()
}

application {
    // Fully qualified main class of your AI-Client
    mainClass.set("Gameserver.AIClient")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

// ShadowJar-Konfiguration für Fat JAR
tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    archiveBaseName.set("gat-ai-client")
    archiveClassifier.set("all")
    archiveVersion.set(project.version.toString())
}

// Optional: Alias-Task zum schnellen Erzeugen des Fat JAR
tasks.register<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("buildFatJar") {
    dependsOn(tasks.shadowJar)
    group = "build"
    description = "Builds a fat JAR including all dependencies."
    archiveBaseName.set("gat-ai-client")
    archiveClassifier.set("all")
    archiveVersion.set(project.version.toString())
}
