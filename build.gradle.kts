plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    // Apache POI für Excel-Verarbeitung
    testImplementation("org.apache.poi:poi-ooxml:5.2.3")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.projectlombok:lombok:1.18.38")
    implementation("org.json:json:20250517")
}

tasks.test {
    useJUnitPlatform()
}