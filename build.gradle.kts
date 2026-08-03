plugins {
    java
    alias(libs.plugins.quarkus)
}

group = "com.quarkus"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    implementation(enforcedPlatform(libs.quarkus.bom))

    // REST layer
    implementation(libs.quarkus.rest.jackson)

    // Persistence: Hibernate ORM (Panache). H2 for the runnable demo,
    // PostgreSQL driver on the classpath for the documented production variant.
    implementation(libs.quarkus.hibernate.orm.panache)
    implementation(libs.quarkus.jdbc.h2)
    implementation(libs.quarkus.jdbc.postgresql)

    // HTTP tenant resolution + ORM bridge
    implementation(libs.multitenancy.http)
    implementation(libs.multitenancy.orm)

    // Tests
    testImplementation(libs.quarkus.junit5)
    testImplementation(libs.rest.assured)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<Test> {
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}
