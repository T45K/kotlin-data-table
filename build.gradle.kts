plugins {
    kotlin("jvm") version "2.4.0"
    kotlin("plugin.power-assert") version "2.4.0"

    `maven-publish`
}

group = "com.github.t45k"
version = "0.1.2"

repositories {
    mavenCentral()
}

val junitVersion = "6.1.0"

dependencies {
    // Needed only by `toDynamicTests`. Exposed as compileOnly so it is not
    // forced onto consumers that do not use the JUnit 5 integration.
    compileOnly("org.junit.jupiter:junit-jupiter-api:$junitVersion")

    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter-api:$junitVersion")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:$junitVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:$junitVersion")
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(25)
}

java {
    withSourcesJar()
    withJavadocJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
