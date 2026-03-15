plugins {
    java
    application
}

group = "com.workshop"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Javalin — lightweight HTTP framework
    implementation("io.javalin:javalin:6.4.0")

    // Jackson — JSON serialization
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")

    // SLF4J — logging (required by Javalin)
    implementation("org.slf4j:slf4j-simple:2.0.16")

    // OpenAPI + Swagger UI
    implementation("io.javalin.community.openapi:javalin-openapi-plugin:6.4.0")
    implementation("io.javalin.community.openapi:javalin-swagger-plugin:6.4.0")
    annotationProcessor("io.javalin.community.openapi:openapi-annotation-processor:6.4.0")

    // Javalin test tools
    testImplementation("io.javalin:javalin-testtools:6.4.0")

    // JUnit 5
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    // AssertJ
    testImplementation("org.assertj:assertj-core:3.27.2")
}

application {
    mainClass = "com.workshop.taskmanager.App"
}

tasks.test {
    useJUnitPlatform()
}
